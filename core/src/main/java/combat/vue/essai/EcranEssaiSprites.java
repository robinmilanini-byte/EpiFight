// EcranEssaiSprites.java — essai de l'issue #23 (sprites de Poséidon)
// Package : combat.vue.essai
// Rôle : le même combat que FightScreen, mais avec les sprites de Poséidon à la place des rectangles
package combat.vue.essai;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import combat.collision.Boite;
import combat.collision.DetecteurCollisions;
import combat.combattant.Combattant;
import combat.combattant.EtatAttaque;
import combat.combattant.Garde;
import combat.combattant.Accroupi;
import combat.combattant.Debout;
import combat.combattant.KO;
import combat.combattant.Marche;
import combat.combattant.Saut;
import combat.combattant.EtatCombattant;
import combat.combattant.Touche;
import combat.coup.Coup;
import combat.coup.FrameData;
import combat.coup.Hauteur;
import combat.inputs.EntreeJeu;
import combat.combattant.Physique;
import combat.moteur.BouclePasFixe;
import combat.moteur.Camp;
import combat.moteur.EcouteurMatch;
import combat.moteur.Match;
import combat.moteur.ResultatRound;
import combat.vue.essai.AnimationsPoseidon.ChocRecu;

/**
 * Essai (#23) : un vrai match à deux au clavier, dessiné avec les sprites de Poséidon.
 *
 * <p>Fichier à part : {@code FightScreen} n'est pas modifié. F1 affiche ou cache les boîtes
 * (corps en vert, hitbox en jaune) pour vérifier que le dessin correspond au modèle. Entrée
 * rejoue le combat depuis le début.</p>
 */
public class EcranEssaiSprites implements Screen {

    private static final float LARGEUR_MONDE = 1600;
    private static final float HAUTEUR_MONDE = 720;
    private static final float LARGEUR_VUE = 1280;

    /** Échelle du dessin : le Poséidon dessiné (222 px) prend la hauteur de son corps (200). */
    private static final float ECHELLE = Physique.HAUTEUR_DEBOUT / AnimationsPoseidon.HAUTEUR_DESSIN;

    /** La musique du combat, cherchée dans assets/sons/musique/ (le premier fichier trouvé). */
    private static final String[] FICHIERS_MUSIQUE = {"sons/musique/combat.ogg", "sons/musique/combat.mp3"};
    /** Volume de la musique, de 0 à 1 : assez bas pour laisser la place aux voix et aux coups. */
    private static final float VOLUME_MUSIQUE = 0.4f;

    /**
     * Le décor animé : la vidéo du manoir découpée en 64 images (8 s à 8 images par seconde ; à 8 s
     * la vidéo revient presque à sa première image, donc la boucle ne se voit pas).
     */
    private static final String DOSSIER_DECOR = "decors/manoir/";
    private static final int IMAGES_DECOR = 64;
    private static final float IMAGES_DECOR_PAR_SECONDE = 8;
    /**
     * Les images font 640 × 360 (16:9). Agrandies à toute la largeur vue (1600), elles font 900 de
     * haut pour 720 à l'écran : on les descend un peu, les combattants se tiennent sur le parvis.
     */
    private static final float DECOR_HAUTEUR = LARGEUR_MONDE * 360f / 640f;
    private static final float DECOR_Y = -120;
    private final Combattant j1;
    private final Combattant j2;
    // Pas final : « rejouer » remplace le match par un nouveau
    private Match match;
    private final BouclePasFixe boucle;

    // Pour chaque combattant : son état au tick d'avant, et depuis combien de ticks il y est
    private final EtatCombattant[] etatPrecedent = new EtatCombattant[2];
    private final int[] ticksDansLEtat = new int[2];
    // Le coup qui l'a touché : l'état Touche ne le garde pas, alors l'écran le note au passage
    private final ChocRecu[] chocRecu = new ChocRecu[2];

    /**
     * Pause ajoutée entre deux rounds, en ticks (2 s) : elle s'ajoute aux 2 s de fin de round et à
     * l'1,5 s d'annonce de Match. Pendant la pause, le match ne joue aucun tick.
     */
    private static final int TICKS_PAUSE_ENTRE_ROUNDS = 120;
    private int ticksDePause;

    /**
     * Coup spécial de l'essai : poing léger + poing moyen ensemble (J1 : R + T, J2 : I + O). Il
     * touche l'adversaire où qu'il soit et lui retire 40 % de sa vie maximale. Il passe par
     * subirCoup du modèle : l'adversaire peut donc le bloquer en reculant (hauteur MILIEU).
     */
    private static final float PART_DE_VIE_SPECIAL = 0.4f;
    private static final int TICKS_ANNONCE_SPECIAL = 60;
    // Les deux poings étaient-ils déjà tenus au tick d'avant ? (on lance au moment où ils le deviennent)
    private final boolean[] specialTenu = new boolean[2];
    private int ticksAnnonceSpecial;
    private String annonceSpecial = "";

    /**
     * La cinématique du spécial : une vidéo découpée en images, dans assets/cinematiques/special/
     * (000.jpg, 001.jpg…). Pendant la vidéo, le match est en pause ; la musique, elle, continue
     * (c'est un Music à part, que rien n'arrête). Sans dossier, le spécial part tout de suite.
     */
    private static final String DOSSIER_CINEMATIQUE = "cinematiques/special/";
    /**
     * 3 ticks par image : la vidéo, découpée à 12 images par seconde (5 ticks), passe 1,7 fois plus
     * vite. 120 images × 3 ticks = 6 s au lieu de 10. Le son (son.wav) a été accéléré pareil, à 6 s.
     */
    private static final int TICKS_PAR_IMAGE_CINEMATIQUE = 3;
    /** Volume du son de la vidéo, de 0 à 1 (la musique, elle, continue à son volume). */
    private static final float VOLUME_SON_CINEMATIQUE = 0.8f;
    // null s'il n'y a pas de son.wav : la vidéo passe alors sans son
    private Sound sonCinematique;
    /**
     * 120 images en 960 × 540 : trop lourd à garder toutes en mémoire. On ne garde qu'une texture,
     * et on y recopie la bonne image (lue depuis le disque) au moment de l'afficher.
     */
    private int imagesCinematique;
    private Texture ecranCinematique;
    private int imageCinematiqueAffichee = -1;
    // Ticks restants de l'animation du spécial, puis de la vidéo (0 : rien en cours), et qui l'a lancé
    private int ticksPreparation;
    private int ticksCinematique;
    private int lanceurCinematique;

    private String annonce = "";
    private boolean boitesVisibles = true;

    private OrthographicCamera camera;
    private Viewport viewport;
    private ShapeRenderer formes;
    private SpriteBatch batch;
    private BitmapFont police;
    private final GlyphLayout mesure = new GlyphLayout();
    private AnimationsPoseidon animations;
    private SonsCoups sons;
    // null tant qu'aucun fichier n'est posé dans assets/sons/musique/
    private Music musique;
    // null si le dossier du décor n'existe pas : on garde alors le fond uni et le sol gris
    private Texture[] decor;
    // Le décor tourne avec le temps affiché (c'est de la vue) : il ne s'arrête pas pendant le hitstop
    private float tempsDecor;

    /**
     * Crée l'écran d'essai.
     *
     * @param j1 le joueur 1
     * @param j2 le joueur 2
     */
    public EcranEssaiSprites(Combattant j1, Combattant j2) {
        this.j1 = j1;
        this.j2 = j2;
        nouveauMatch();
        // La boucle relit le champ match à chaque tick : elle suit donc le nouveau match après « rejouer »
        this.boucle = new BouclePasFixe(() -> {
            if (ticksPreparation > 0) {
                // L'animation du spécial : le match attend ; à la fin, la vidéo
                ticksPreparation--;
                if (ticksPreparation == 0) {
                    apresAnimationSpecial();
                }
                return;
            }
            if (ticksCinematique > 0) {
                // La vidéo du spécial passe : le match attend ; à la dernière image, le coup part
                ticksCinematique--;
                if (ticksCinematique == 0) {
                    appliquerSpecialDuLanceur();
                }
                return;
            }
            if (ticksDePause > 0) {
                ticksDePause--;     // entre deux rounds : le match attend
                return;
            }
            match.tick();
            compterTicks(0, j1, j2);
            compterTicks(1, j2, j1);
            lancerSpecial(0, j1, j2);
            lancerSpecial(1, j2, j1);
            if (ticksAnnonceSpecial > 0 && --ticksAnnonceSpecial == 0 && annonce.equals(annonceSpecial)) {
                annonce = "";
            }
        });
    }

    /**
     * Crée un match tout neuf. Le constructeur du Match remet les deux combattants au début d'un
     * round (vie pleine, position de départ, debout) : rejouer, c'est juste refaire un Match.
     */
    private void nouveauMatch() {
        match = new Match(j1, j2, () -> DetecteurCollisions.resoudre(j1, j2));
        annonce = "";
        ticksDePause = 0;
        ticksAnnonceSpecial = 0;
        ticksPreparation = 0;
        ticksCinematique = 0;
        if (sonCinematique != null) {
            sonCinematique.stop();      // rejouer pendant la vidéo : on coupe aussi son son
        }
        etatPrecedent[0] = null;
        etatPrecedent[1] = null;
        match.ajouterEcouteur(new EcouteurMatch() {
            @Override
            public void debutRound(int numero) {
                annonce = "Round " + numero;
                if (numero > 1) {
                    // Les combattants sont déjà remis en place : on laisse « Round 2 » affiché plus longtemps
                    ticksDePause = TICKS_PAUSE_ENTRE_ROUNDS;
                }
            }

            @Override
            public void debutCombat() {
                annonce = "";
            }

            @Override
            public void finRound(ResultatRound resultat) {
                annonce = resultat.estNul() ? "Round nul" : resultat.vainqueur() + " gagne le round";
                if (!resultat.estNul()) {
                    // Pose de victoire dès la fin du round ; nouveauRound() le remettra debout
                    (resultat.vainqueur() == Camp.J1 ? j1 : j2).gagner();
                }
            }

            @Override
            public void finMatch(Camp vainqueur) {
                annonce = vainqueur == null ? "Match nul" : vainqueur + " gagne le match !";
                if (vainqueur != null) {
                    (vainqueur == Camp.J1 ? j1 : j2).gagner();
                }
            }
        });
    }

    /**
     * Compte depuis combien de ticks le combattant est dans son état. Un nouvel état est un nouvel
     * objet (patron État) : on remet le compteur à 0. Pendant le gel (hitstop), on n'avance pas.
     *
     * <p>S'il vient d'être touché, on note le coup que l'adversaire est en train de donner : au
     * tick du choc, l'adversaire est encore dans son attaque.</p>
     */
    private void compterTicks(int i, Combattant c, Combattant adversaire) {
        if (c.etat() != etatPrecedent[i]) {
            EtatCombattant avant = etatPrecedent[i];
            etatPrecedent[i] = c.etat();
            ticksDansLEtat[i] = 0;
            boolean vientDEtreTouche = c.etat() instanceof Touche;
            chocRecu[i] = vientDEtreTouche && adversaire.etat() instanceof EtatAttaque attaque
                    ? new ChocRecu(attaque.coup(), AnimationsPoseidon.boutonDuCoup(adversaire, attaque.coup()), false)
                    : null;
            jouerSonDuChangement(c, avant, chocRecu[i]);
        } else if (!match.estGele() || match.estFini()) {
            // Match fini : Match ne joue plus aucun tick, donc le gel du coup gagnant ne retombe
            // jamais. On avance quand même, sinon K.O. et victoire resteraient figés.
            ticksDansLEtat[i]++;
        }
    }

    /**
     * Un combattant vient de changer d'état : le son qui va avec. Un nouvel état « attaque » : le
     * vent du coup. « Touché » : l'impact. « K.O. » : l'impact fort. « Garde » : le coup bloqué
     * (dans le modèle, on n'entre en Garde qu'en bloquant un coup). « Accroupi » : le vent, mais
     * seulement s'il se baisse vraiment (depuis debout ou en marchant) : après un coup accroupi
     * ou une garde basse, le modèle recrée un Accroupi alors qu'il était déjà baissé.
     *
     * @param c le combattant qui vient de changer d'état
     * @param avant son état d'avant (null au tout début)
     * @param choc le coup reçu, s'il vient d'être touché
     */
    private void jouerSonDuChangement(Combattant c, EtatCombattant avant, ChocRecu choc) {
        if (sons == null) {
            return;
        }
        EtatCombattant etat = c.etat();
        if (etat instanceof EtatAttaque attaque) {
            sons.coupLance(SonsCoups.force(AnimationsPoseidon.boutonDuCoup(c, attaque.coup())));
        } else if (etat instanceof Touche && choc != null) {
            sons.impact(SonsCoups.force(choc.bouton()));
        } else if (etat instanceof KO) {
            sons.impact(SonsCoups.Force.FORT);
        } else if (etat instanceof Garde) {
            sons.garde();
        } else if (etat instanceof Saut) {
            // Un nouvel état Saut n'est créé qu'au décollage : un seul son par saut
            sons.saut();
        } else if (etat instanceof Accroupi && (avant instanceof Debout || avant instanceof Marche)) {
            sons.accroupi();
        }
    }

    /**
     * Coup spécial : lancé au tick où le lanceur se met à tenir ses deux poings (léger + moyen).
     * Seulement pendant le combat, et pas pendant un gel.
     *
     * @param i 0 pour J1, 1 pour J2
     * @param lanceur celui qui tient les deux poings
     * @param cible son adversaire
     */
    private void lancerSpecial(int i, Combattant lanceur, Combattant cible) {
        boolean tenu = lanceur.appuie(EntreeJeu.POING_LEGER) && lanceur.appuie(EntreeJeu.POING_MOYEN);
        boolean vientDeLancer = tenu && !specialTenu[i];
        specialTenu[i] = tenu;
        if (!vientDeLancer || match.phase() != Match.Phase.COMBAT || match.estGele()) {
            return;
        }
        // 1. D'abord l'animation du spécial (le sprite), match en pause ; la vidéo vient ensuite
        lanceurCinematique = i;
        ticksPreparation = AnimationsPoseidon.DUREE_SPECIAL;
    }

    /** 2. Fin de l'animation : la vidéo s'il y en a une, sinon le coup part tout de suite. */
    private void apresAnimationSpecial() {
        if (imagesCinematique > 0) {
            // Le coup ne sera appliqué qu'à la dernière image de la vidéo
            ticksCinematique = imagesCinematique * TICKS_PAR_IMAGE_CINEMATIQUE;
            if (sonCinematique != null) {
                sonCinematique.play(VOLUME_SON_CINEMATIQUE);   // par-dessus la musique, qui continue
            }
            return;
        }
        appliquerSpecialDuLanceur();
    }

    /** 3. Le coup part, du lanceur vers son adversaire. */
    private void appliquerSpecialDuLanceur() {
        boolean j1Lance = lanceurCinematique == 0;
        appliquerSpecial(lanceurCinematique, j1Lance ? j1 : j2, j1Lance ? j2 : j1);
    }

    /**
     * Applique le coup spécial : dégâts, gel, annonce et réaction de la cible.
     *
     * <p>Avec la vidéo, la garde se décide sur les touches que la cible tenait au lancement : le
     * match était en pause pendant la vidéo, il n'a donc pas relu les touches.</p>
     */
    private void appliquerSpecial(int i, Combattant lanceur, Combattant cible) {
        Coup special = coupSpecial(cible);
        boolean bloque = cible.subirCoup(special, lanceur);
        match.geler(special.frameData().hitstop());

        annonceSpecial = (i == 0 ? "J1" : "J2") + (bloque ? " : spécial bloqué !" : " : coup spécial !");
        annonce = annonceSpecial;
        ticksAnnonceSpecial = TICKS_ANNONCE_SPECIAL;

        // La cible vient de changer d'état hors du tick du match : on note nous-mêmes le coup reçu
        // (réaction du spécial : la bouée)
        int j = 1 - i;
        etatPrecedent[j] = cible.etat();
        ticksDansLEtat[j] = 0;
        chocRecu[j] = bloque ? null : new ChocRecu(special, null, true);
        if (sons != null) {
            if (bloque) {
                sons.garde();
            } else {
                sons.impact(SonsCoups.Force.FORT);
            }
        }
    }

    /** Le coup spécial : 40 % de la vie maximale de la cible, hauteur MILIEU. */
    private static Coup coupSpecial(Combattant cible) {
        int degats = Math.round(PART_DE_VIE_SPECIAL * cible.vieMax());
        // démarrage, actif, récupération, hitstun, blockstun, hitstop
        // hitstun 60 (1 s) : le temps de voir la réaction à la bouée en entier
        FrameData frameData = new FrameData(1, 1, 1, 60, 20, 20);
        // recul 60 ; la hitbox ne sert pas : le coup touche sans passer par les collisions
        return new Coup(frameData, degats, 60, Hauteur.MILIEU, new Boite(0, 0, 1, 1));
    }

    @Override
    public void show() {
        camera = new OrthographicCamera();
        viewport = new FitViewport(LARGEUR_MONDE, HAUTEUR_MONDE, camera);
        formes = new ShapeRenderer();
        batch = new SpriteBatch();
        police = new BitmapFont();
        police.getData().setScale(2.5f);
        animations = new AnimationsPoseidon();
        sons = new SonsCoups();
        chargerDecor();
        chargerCinematique();
        lancerMusique();
    }

    /** Fichier d'une image de la cinématique : 000.jpg, 001.jpg… */
    private static FileHandle imageCinematique(int numero) {
        return Gdx.files.internal(DOSSIER_CINEMATIQUE + String.format("%03d.jpg", numero));
    }

    /**
     * Prépare la cinématique : compte les images (jusqu'à la première absente) et crée la texture
     * unique à partir de la première.
     */
    private void chargerCinematique() {
        while (imageCinematique(imagesCinematique).exists()) {
            imagesCinematique++;
        }
        if (imagesCinematique > 0) {
            // Créée depuis une Pixmap, et pas depuis le fichier : LibGDX refuse de redessiner
            // (Texture.draw) dans une texture chargée d'un fichier, qu'il gère lui-même
            Pixmap premiere = new Pixmap(imageCinematique(0));
            ecranCinematique = new Texture(premiere);
            premiere.dispose();
            ecranCinematique.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            imageCinematiqueAffichee = 0;
        }
        // Sound (et pas Music) : un son court, chargé en entier, qui part tout de suite
        FileHandle son = Gdx.files.internal(DOSSIER_CINEMATIQUE + "son.wav");
        if (son.exists()) {
            sonCinematique = Gdx.audio.newSound(son);
        }
    }

    /** Recopie l'image demandée dans la texture de la cinématique, si ce n'est pas déjà elle. */
    private void afficherImageCinematique(int numero) {
        if (numero == imageCinematiqueAffichee) {
            return;
        }
        Pixmap image = new Pixmap(imageCinematique(numero));
        ecranCinematique.draw(image, 0, 0);
        image.dispose();
        imageCinematiqueAffichee = numero;
    }

    /** Charge les images du décor animé, s'il y en a. */
    private void chargerDecor() {
        if (!Gdx.files.internal(DOSSIER_DECOR + "00.jpg").exists()) {
            return;
        }
        decor = new Texture[IMAGES_DECOR];
        for (int i = 0; i < IMAGES_DECOR; i++) {
            decor[i] = new Texture(DOSSIER_DECOR + String.format("%02d.jpg", i));
            decor[i].setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        }
    }

    /**
     * Music (et pas Sound) : un morceau long est lu petit à petit depuis le fichier, au lieu d'être
     * chargé en entier en mémoire. S'il n'y a pas encore de fichier, l'essai tourne sans musique.
     */
    private void lancerMusique() {
        for (String chemin : FICHIERS_MUSIQUE) {
            FileHandle fichier = Gdx.files.internal(chemin);
            if (fichier.exists()) {
                musique = Gdx.audio.newMusic(fichier);
                musique.setLooping(true);       // repart au début à la fin du morceau
                musique.setVolume(VOLUME_MUSIQUE);
                musique.play();
                return;
            }
        }
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.F1)) {
            boitesVisibles = !boitesVisibles;   // touche de la vue seulement, pas du modèle
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            nouveauMatch();                     // rejouer le combat depuis le round 1
        }
        boucle.avancer(delta);

        Gdx.gl.glClearColor(0.15f, 0.15f, 0.2f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Caméra : entre les deux combattants, sans sortir de l'arène
        float milieu = (j1.x() + j2.x()) / 2f;
        camera.position.x = Math.max(LARGEUR_VUE / 2f, Math.min(Physique.LARGEUR_ARENE - LARGEUR_VUE / 2f, milieu));
        camera.position.y = HAUTEUR_MONDE / 2f;
        camera.update();

        // 0. Le décor animé, en premier : tout le reste se dessine par-dessus. Il suit la caméra.
        if (decor != null) {
            tempsDecor += delta;
            Texture image = decor[(int) (tempsDecor * IMAGES_DECOR_PAR_SECONDE) % IMAGES_DECOR];
            batch.setProjectionMatrix(camera.combined);
            batch.begin();
            batch.draw(image, camera.position.x - LARGEUR_MONDE / 2f, DECOR_Y, LARGEUR_MONDE, DECOR_HAUTEUR);
            batch.end();
        }

        // 1. Le sol (seulement sans décor) et les barres de vie
        formes.setProjectionMatrix(camera.combined);
        formes.begin(ShapeRenderer.ShapeType.Filled);
        if (decor == null) {
            formes.setColor(0.3f, 0.3f, 0.3f, 1f);
            formes.rect(0, 0, LARGEUR_MONDE, 20);
        }
        formes.setColor(0.2f, 0.8f, 0.2f, 1f);
        formes.rect(50, 640, 400f * j1.vie() / j1.vieMax(), 25);
        formes.rect(LARGEUR_MONDE - 450, 640, 400f * j2.vie() / j2.vieMax(), 25);
        formes.end();

        // 2. Les sprites ; J2 prend la couleur alternative (teinte cyan, GDD § 8)
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        dessiner(j1, 0);
        batch.setColor(0.6f, 0.95f, 1f, 1f);
        dessiner(j2, 1);
        batch.setColor(1f, 1f, 1f, 1f);
        police.draw(batch, String.valueOf(match.secondesRestantes()), LARGEUR_MONDE / 2f - 20f, 675f);
        mesure.setText(police, annonce);
        police.draw(batch, annonce, camera.position.x - mesure.width / 2f, 420f);
        batch.end();

        // 3. La cinématique du spécial, par-dessus tout le combat : un fond noir sur toute la vue,
        //    puis la vidéo en 16:9 au milieu (1280 × 720)
        if (ticksCinematique > 0) {
            int ecoule = imagesCinematique * TICKS_PAR_IMAGE_CINEMATIQUE - ticksCinematique;
            afficherImageCinematique(Math.min(imagesCinematique - 1, ecoule / TICKS_PAR_IMAGE_CINEMATIQUE));
            Texture image = ecranCinematique;
            formes.begin(ShapeRenderer.ShapeType.Filled);
            formes.setColor(0f, 0f, 0f, 1f);
            formes.rect(camera.position.x - LARGEUR_MONDE / 2f, 0, LARGEUR_MONDE, HAUTEUR_MONDE);
            formes.end();
            batch.begin();
            batch.draw(image, camera.position.x - LARGEUR_VUE / 2f, 0, LARGEUR_VUE, HAUTEUR_MONDE);
            batch.end();
            return;     // pas de boîtes de debug sur la vidéo
        }

        // 4. Les boîtes du modèle par-dessus (F1)
        if (boitesVisibles) {
            formes.begin(ShapeRenderer.ShapeType.Line);
            for (Combattant c : new Combattant[] {j1, j2}) {
                Boite corps = c.hurtbox();
                formes.setColor(0.2f, 1f, 0.2f, 1f);
                formes.rect(corps.x(), corps.y(), corps.largeur(), corps.hauteur());
                Boite hitbox = c.hitboxActive();
                if (hitbox != null) {
                    formes.setColor(1f, 0.9f, 0.1f, 1f);
                    formes.rect(hitbox.x(), hitbox.y(), hitbox.largeur(), hitbox.hauteur());
                }
            }
            formes.end();
        }
    }

    /**
     * Dessine un combattant : l'ancre (milieu du corps, ligne des pieds) tombe sur sa position
     * (x, y) du modèle. S'il regarde à gauche, une largeur négative retourne l'image (miroir).
     */
    private void dessiner(Combattant c, int i) {
        Camp camp = i == 0 ? Camp.J1 : Camp.J2;
        boolean gagneLeMatch = match.estFini() && match.vainqueur() == camp;
        TextureRegion image = ticksPreparation > 0 && i == lanceurCinematique
                ? animations.imageSpecial(AnimationsPoseidon.DUREE_SPECIAL - ticksPreparation)
                : animations.image(c, ticksDansLEtat[i], chocRecu[i], gagneLeMatch);
        float taille = AnimationsPoseidon.TAILLE_IMAGE * ECHELLE;
        float ancreX = AnimationsPoseidon.ANCRE_X * ECHELLE;
        float y = c.y() - AnimationsPoseidon.ANCRE_Y * ECHELLE;
        if (c.regardeVersDroite()) {
            batch.draw(image, c.x() - ancreX, y, taille, taille);
        } else {
            batch.draw(image, c.x() + ancreX, y, -taille, taille);
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void pause() {
        // Rien à faire pour l'essai.
    }

    @Override
    public void resume() {
        // Rien à faire pour l'essai.
    }

    @Override
    public void hide() {
        // On quitte l'écran : la musique s'arrête
        if (musique != null) {
            musique.stop();
        }
    }

    @Override
    public void dispose() {
        formes.dispose();
        batch.dispose();
        police.dispose();
        animations.dispose();
        sons.dispose();
        if (decor != null) {
            for (Texture image : decor) {
                image.dispose();
            }
        }
        if (ecranCinematique != null) {
            ecranCinematique.dispose();
        }
        if (sonCinematique != null) {
            sonCinematique.dispose();
        }
        if (musique != null) {
            musique.dispose();   // comme une texture : on rend la mémoire et le lecteur audio
        }
    }
}
