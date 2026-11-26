package combat.vue;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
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
import combat.combattant.*;
import combat.coup.Coup;
import combat.coup.FrameData;
import combat.coup.Hauteur;
import combat.inputs.EntreeJeu;
import combat.moteur.*;
import combat.vue.ecrans.CommandesMenu;
import combat.vue.ecrans.EcranPause;
import combat.vue.ecrans.NavigationEcrans;

/**
 * L'écran de combat : il fait tourner le modèle ({@link combat.moteur.Match}) à intervalle fixe,
 * puis dessine tout — décor, combattants, barres de vie, texte de debug (touche F1), pause —
 * et transmet les entrées clavier/manette au joueur humain.
 */
public class FightScreen implements Screen {

    private static final float WORLD_WIDTH = 1600;
    private static final float WORLD_HEIGHT = 720;
    private static final float VIEWPORT_WIDTH = 1280f;

    private static final float ECHELLE = Physique.HAUTEUR_DEBOUT / AnimationsCombattant.HAUTEUR_DESSIN;

    private static final String[] FICHIERS_MUSIQUE = {"sons/musique/combat.ogg", "sons/musique/combat.mp3"};
    private static final float VOLUME_MUSIQUE = 0.4f;

    private static final String DOSSIER_DECOR = "decors/manoir/";
    private static final int IMAGES_DECOR = 64;
    private static final float IMAGES_DECOR_PAR_SECONDE = 8;
    private static final float DECOR_HAUTEUR = WORLD_WIDTH * 360f / 640f;
    private static final float DECOR_Y = -80;

    // --- Rendu : couleurs, HUD (positions par rapport au bord de l'écran) ---
    private static final Color COULEUR_FOND = new Color(0.15f, 0.15f, 0.2f, 1f);
    private static final Color COULEUR_SOL = new Color(0.3f, 0.3f, 0.3f, 1f);
    private static final float HAUTEUR_SOL = 100f;
    private static final Color TEINTE_J2 = new Color(0.6f, 0.95f, 1f, 1f);
    private static final float CHRONO_Y = 675f;
    private static final float ANNONCE_Y = 420f;
    private static final float ECHELLE_TEXTE = 2.5f;

    private final Combattant combattant1;
    private final Combattant combattant2;
    private Match match;
    private final BouclePasFixe bouclePasFixe;

    private AnimationsCombattant animJ1;
    private AnimationsCombattant animJ2;
    private final EtatCombattant[] etatPrecedent = new EtatCombattant[2];
    private final int[] ticksDansLEtat = new int[2];
    private final AnimationsCombattant.ChocRecu[] chocRecu = new AnimationsCombattant.ChocRecu[2];

    private static final int TICKS_PAUSE_ENTRE_ROUNDS = 120;
    private int ticksDePause;

    private static final float PART_DE_VIE_SPECIAL = 0.4f;
    // La zone du spécial, dessinée pendant l'animation (#38)
    private static final Color COULEUR_ZONE_SPECIALE = new Color(1f, 0.9f, 0.4f, 0.25f);
    private static final Color COULEUR_BORD_ZONE = new Color(1f, 0.95f, 0.6f, 0.8f);
    /** Hitstun du spécial : 1 s de chute (AnimationsCombattant.DUREE_CHUTE), puis 1 s à terre. */
    private static final int HITSTUN_SPECIAL = 120;
    private static final int TICKS_ANNONCE_SPECIAL = 60;
    private final boolean[] specialTenu = new boolean[2];
    private int ticksAnnonceSpecial;
    private String annonceSpecial = "";

    /** Le dossier de chaque joueur dans assets/combattants/ (et assets/cinematiques/). */
    private static final String[] DOSSIERS = {"poseidon", "zeus"};

    private static final int TICKS_PAR_IMAGE_CINEMATIQUE = 3;
    // La cinématique du spécial de chaque joueur (celle de son dieu)
    private final Cinematique[] cinematiques = new Cinematique[2];
    private int ticksPreparation;
    private int ticksCinematique;
    private int lanceurCinematique;

    private static final int TICKS_COMBATTEZ = 60;
    private String annonce = "";
    private int ticksAvantEffacer;
    /** Mode debug (#18) : éteint au démarrage, F1 l'allume ou l'éteint. */
    private boolean debugVisible = false;

    // Écrans (#37) : pause par-dessus le combat, puis l'écran de victoire après la fin du match
    private static final float DELAI_ECRAN_VICTOIRE = 4f;   // secondes : le temps de voir la provocation
    private final NavigationEcrans navigation;
    private final CommandesMenu commandes = new CommandesMenu();
    private final EcranPause ecranPause = new EcranPause();
    private boolean enPause;
    private float tempsDepuisFinMatch;
    private boolean victoireDemandee;
    private final RenduDebug renduDebug = new RenduDebug();

    /** Éditeur de boîtes (#32) : F2 dans le mode debug. Ouvert, il remplace le combat. */
    private EditeurBoites editeurBoites;

    private OrthographicCamera camera;
    private Viewport viewport;
    // Le HUD, le chrono, les annonces et la cinématique : une caméra fixe, sans zoom ni tremblement
    private OrthographicCamera cameraHud;
    private Viewport viewportHud;
    private ShapeRenderer shapeRenderer;
    private SpriteBatch spriteBatch;
    private BitmapFont font;
    private final GlyphLayout mesureTexte = new GlyphLayout();

    private SonsEtEffets sons;
    private Hud hud;
    private final CameraCombat effetsCamera = new CameraCombat();
    private Music musique;
    private Texture[] decor;
    private float tempsDecor;

    /**
     * Crée l'écran du combat.
     *
     * @param navigation pour la pause (retour au titre) et l'écran de victoire
     * @param p1 le combattant de J1
     * @param p2 le combattant de J2
     */
    public FightScreen(NavigationEcrans navigation, Combattant p1, Combattant p2) {
        this.navigation = navigation;
        this.combattant1 = p1;
        this.combattant2 = p2;
        nouveauMatch();

        this.bouclePasFixe = new BouclePasFixe(() -> {
            if (ticksPreparation > 0) {
                ticksPreparation--;
                if (ticksPreparation == 0) {
                    apresAnimationSpecial();
                }
                return;
            }
            if (ticksCinematique > 0) {
                ticksCinematique--;
                if (ticksCinematique == 0) {
                    appliquerSpecialDuLanceur();
                }
                return;
            }
            if (ticksDePause > 0) {
                ticksDePause--;
                return;
            }
            match.tick();
            compterTicks(0, combattant1, combattant2);
            compterTicks(1, combattant2, combattant1);
            lancerSpecial(0, combattant1, combattant2);
            lancerSpecial(1, combattant2, combattant1);

            if (ticksAvantEffacer > 0) {
                ticksAvantEffacer--;
                if (ticksAvantEffacer == 0) {
                    annonce = "";
                }
            }

            if (ticksAnnonceSpecial > 0 && --ticksAnnonceSpecial == 0 && annonce.equals(annonceSpecial)) {
                annonce = "";
            }
        });
    }

    private void nouveauMatch() {
        match = new Match(combattant1, combattant2, () -> DetecteurCollisions.resoudre(combattant1, combattant2));
        annonce = "";
        ticksDePause = 0;
        ticksAnnonceSpecial = 0;
        ticksPreparation = 0;
        ticksCinematique = 0;
        enPause = false;
        tempsDepuisFinMatch = 0;
        victoireDemandee = false;
        for (Cinematique cinematique : cinematiques) {
            if (cinematique != null) {
                cinematique.arreterSon();
            }
        }
        etatPrecedent[0] = null;
        etatPrecedent[1] = null;
        match.ajouterEcouteur(new EcouteurMatch() {
            @Override
            public void debutRound(int numero) {
                annonce = "Round " + numero;
                if (numero > 1) {
                    ticksDePause = TICKS_PAUSE_ENTRE_ROUNDS;
                }
            }

            @Override
            public void debutCombat() {
                annonce = "Fight !";
                ticksAvantEffacer = TICKS_COMBATTEZ;
            }

            @Override
            public void finRound(ResultatRound resultat) {
                annonce = resultat.estNul() ? "Round nul" : resultat.vainqueur() + " gagne le round";
                if (!resultat.estNul()) {
                    (resultat.vainqueur() == Camp.J1 ? combattant1 : combattant2).gagner();
                }
            }

            @Override
            public void finMatch(Camp vainqueur) {
                annonce = vainqueur == null ? "Match nul" : vainqueur + " gagne le match !";
                if (vainqueur != null) {
                    (vainqueur == Camp.J1 ? combattant1 : combattant2).gagner();
                }
            }
        });
    }

    private void compterTicks(int i, Combattant c, Combattant adversaire) {
        if (c.etat() != etatPrecedent[i]) {
            EtatCombattant avant = etatPrecedent[i];
            etatPrecedent[i] = c.etat();
            ticksDansLEtat[i] = 0;
            boolean vientDEtreTouche = c.etat().pose() == Pose.TOUCHE;
            chocRecu[i] = vientDEtreTouche && adversaire.etat() instanceof EtatAttaque attaque
                    ? new AnimationsCombattant.ChocRecu(attaque.coup(), AnimationsCombattant.boutonDuCoup(adversaire, attaque.coup()), false)
                    : null;
            // L'écran tremble sur les coups moyens et forts reçus (pas en garde), et au K.O.
            if (chocRecu[i] != null) {
                effetsCamera.trembler(CameraCombat.amplitudePour(SonsEtEffets.force(chocRecu[i].bouton())));
            } else if (c.etat().pose() == Pose.KO) {
                effetsCamera.trembler(CameraCombat.AMPLITUDE_FORT);
            }
            jouerSonDuChangement(c, avant, chocRecu[i]);
        } else if (!match.estGele() || match.estFini()) {
            ticksDansLEtat[i]++;
        }
    }

    private void jouerSonDuChangement(Combattant c, EtatCombattant avant, AnimationsCombattant.ChocRecu choc) {
        if (sons == null) return;
        EtatCombattant etat = c.etat();
        switch (etat.pose()) {
            case ATTAQUE -> {
                EtatAttaque attaque = (EtatAttaque) etat; 
                sons.coupLance(SonsEtEffets.force(AnimationsCombattant.boutonDuCoup(c, attaque.coup())));
            }
            case TOUCHE -> {
                if (choc != null) {
                    sons.impact(SonsEtEffets.force(choc.bouton()));
                }
            }
            case KO -> sons.impact(SonsEtEffets.Force.FORT);
            case GARDE -> sons.garde();
            case SAUT -> sons.saut();
            case ACCROUPI -> {
                if (avant != null && (avant.pose() == Pose.DEBOUT || avant.pose() == Pose.MARCHE)) {
                    sons.accroupi();
                }
            }
            case DEBOUT, MARCHE, DASH, VICTOIRE -> { }
        }
    }

    /**
     * Dessine le combattant à sa position : l'image est posée sur son ancre, et tournée
     * selon le sens du regard.
     *
     * @param lot le lot de dessin, déjà {@code begin()}
     * @param image la région à dessiner (attente, coup, spécial…)
     * @param c le combattant, pour sa position et son sens
     */
    private static void dessinerCombattant(SpriteBatch lot, TextureRegion image, Combattant c) {
        float taille = AnimationsCombattant.TAILLE_IMAGE * ECHELLE;
        float ancreX = AnimationsCombattant.ANCRE_X * ECHELLE;
        float y = c.y() - AnimationsCombattant.ANCRE_Y * ECHELLE;
        if (c.regardeVersDroite()) {
            lot.draw(image, c.x() - ancreX, y, taille, taille);
        } else {
            lot.draw(image, c.x() + ancreX, y, -taille, taille);
        }
    }

    /**
     * La zone du spécial : un demi-cercle transparent qui grandit autour des pieds du lanceur
     * pendant l'animation, jusqu'au rayon où il touche (Physique.RAYON_SPECIAL).
     */
    private void dessinerZoneSpeciale(Combattant lanceur) {
        float avancement = 1f - (float) ticksPreparation / AnimationsCombattant.DUREE_SPECIAL;
        float rayon = Physique.RAYON_SPECIAL * Math.min(1f, avancement * 3f);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(COULEUR_ZONE_SPECIALE);
        shapeRenderer.arc(lanceur.x(), lanceur.y(), rayon, 0, 180, 48);
        shapeRenderer.end();
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(COULEUR_BORD_ZONE);
        shapeRenderer.arc(lanceur.x(), lanceur.y(), rayon, 0, 180, 48);
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void lancerSpecial(int i, Combattant lanceur, Combattant cible) {
        boolean tenu = lanceur.appuie(EntreeJeu.POING_LEGER) && lanceur.appuie(EntreeJeu.POING_MOYEN);
        boolean vientDeLancer = tenu && !specialTenu[i];
        specialTenu[i] = tenu;
        if (!vientDeLancer || match.phase() != Match.Phase.COMBAT || match.estGele()) {
            return;
        }
        // Une fois par round : s'il a déjà servi, la touche ne fait rien (#38)
        if (!lanceur.utiliserSpecial()) {
            return;
        }
        lanceurCinematique = i;
        ticksPreparation = AnimationsCombattant.DUREE_SPECIAL;
    }

    private void apresAnimationSpecial() {
        // La zone s'est déployée autour du lanceur : l'adversaire est-il dedans ? (#38)
        boolean j1Lance = lanceurCinematique == 0;
        Combattant lanceur = j1Lance ? combattant1 : combattant2;
        Combattant cible = j1Lance ? combattant2 : combattant1;
        if (!DetecteurCollisions.dansLaZoneSpeciale(lanceur, cible)) {
            annonceSpecial = (j1Lance ? "J1" : "J2") + " : spécial raté !";
            annonce = annonceSpecial;
            ticksAnnonceSpecial = TICKS_ANNONCE_SPECIAL;
            return;
        }
        Cinematique cinematique = cinematiques[lanceurCinematique];
        if (cinematique != null && cinematique.nombreImages() > 0) {
            ticksCinematique = cinematique.nombreImages() * TICKS_PAR_IMAGE_CINEMATIQUE;
            cinematique.jouerSon();
            return;
        }
        appliquerSpecialDuLanceur();
    }

    private void appliquerSpecialDuLanceur() {
        boolean j1Lance = lanceurCinematique == 0;
        appliquerSpecial(lanceurCinematique, j1Lance ? combattant1 : combattant2, j1Lance ? combattant2 : combattant1);
    }

    private void appliquerSpecial(int i, Combattant lanceur, Combattant cible) {
        Coup special = coupSpecial(cible);
        boolean bloque = cible.subirCoup(special, lanceur, true);   // le spécial met à terre
        match.geler(special.frameData().hitstop());

        annonceSpecial = (i == 0 ? "J1" : "J2") + (bloque ? " : spécial bloqué !" : " : coup spécial !");
        annonce = annonceSpecial;
        ticksAnnonceSpecial = TICKS_ANNONCE_SPECIAL;

        int j = 1 - i;
        etatPrecedent[j] = cible.etat();
        ticksDansLEtat[j] = 0;
        chocRecu[j] = bloque ? null : new AnimationsCombattant.ChocRecu(special, null, true);
        if (!bloque) {
            effetsCamera.trembler(CameraCombat.AMPLITUDE_SPECIAL);
        }
        if (sons != null) {
            if (bloque) sons.garde();
            else sons.impact(SonsEtEffets.Force.FORT);
        }
    }

    private static Coup coupSpecial(Combattant cible) {
        int degats = Math.round(PART_DE_VIE_SPECIAL * cible.vieMax());
        FrameData frameData = new FrameData(1, 1, 1, HITSTUN_SPECIAL, 20, 20);
        return new Coup(frameData, degats, 60, Hauteur.MILIEU, new Boite(0, 0, 1, 1));
    }

    @Override
    public void show() {
        animJ1 = new AnimationsCombattant(DOSSIERS[0], DOSSIERS[1]);
        animJ2 = new AnimationsCombattant(DOSSIERS[1], DOSSIERS[0]);
        hud = new Hud(DOSSIERS[0], DOSSIERS[1]);
        sons = new SonsEtEffets();
        chargerDecor();
        cinematiques[0] = Cinematique.pour(DOSSIERS[0]);
        cinematiques[1] = Cinematique.pour(DOSSIERS[1]);
        lancerMusique();

        camera = new OrthographicCamera();
        camera.zoom = CameraCombat.ZOOM;   // la caméra est rapprochée : les combattants sont plus grands
        viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        cameraHud = new OrthographicCamera();
        viewportHud = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, cameraHud);
        shapeRenderer = new ShapeRenderer();

        spriteBatch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(ECHELLE_TEXTE);
    }

    private void chargerDecor() {
        if (!Gdx.files.internal(DOSSIER_DECOR + "00.jpg").exists()) return;
        decor = new Texture[IMAGES_DECOR];
        for (int i = 0; i < IMAGES_DECOR; i++) {
            decor[i] = new Texture(DOSSIER_DECOR + String.format("%02d.jpg", i));
            decor[i].setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        }
    }

    private void lancerMusique() {
        for (String chemin : FICHIERS_MUSIQUE) {
            FileHandle fichier = Gdx.files.internal(chemin);
            if (fichier.exists()) {
                musique = Gdx.audio.newMusic(fichier);
                musique.setLooping(true);
                musique.setVolume(VOLUME_MUSIQUE);
                musique.play();
                return;
            }
        }
    }

    @Override
    public void render(float delta) {
        if (editeurBoites != null) {
            commandes.lire();   // garde les commandes à jour : l'Échap qui ferme l'éditeur n'ouvre pas la pause
            rendreLEditeur();
            return;                                  // le combat est en pause tant que l'éditeur est ouvert
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.F1)) {
            debugVisible = !debugVisible;
        }
        if (debugVisible && Gdx.input.isKeyJustPressed(Input.Keys.F2)) {
            ouvrirLEditeur();
            return;
        }
        reagirAuxCommandes();
        if (!enPause) {
            bouclePasFixe.avancer(delta);
            attendreLEcranDeVictoire(delta);
        }

        Gdx.gl.glClearColor(COULEUR_FOND.r, COULEUR_FOND.g, COULEUR_FOND.b, COULEUR_FOND.a);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        Combattant j1 = combattant1;
        Combattant j2 = combattant2;

        // Avec le zoom, la caméra voit une partie de l'arène : elle suit le milieu des deux
        // combattants, sans montrer ce qu'il y a derrière les murs
        float largeurVue = WORLD_WIDTH * CameraCombat.ZOOM;
        float hauteurVue = WORLD_HEIGHT * CameraCombat.ZOOM;
        float targetX = (j1.x() + j2.x()) / 2f;
        float minCameraX = largeurVue / 2f;
        float maxCameraX = Physique.LARGEUR_ARENE - largeurVue / 2f;
        float cameraX = Math.max(minCameraX, Math.min(maxCameraX, targetX));

        // Le décor et les combattants sont dessinés avec la caméra qui tremble ; le HUD, plus bas, sans
        effetsCamera.mettreAJour(delta);
        camera.position.x = cameraX + effetsCamera.decalageX();
        camera.position.y = CameraCombat.BAS_VUE + hauteurVue / 2f + effetsCamera.decalageY();
        camera.update();

        if (decor != null) {
            tempsDecor += delta;
            Texture image = decor[(int) (tempsDecor * IMAGES_DECOR_PAR_SECONDE) % IMAGES_DECOR];
            // Parallaxe : le décor, à peine plus large que la vue, glisse moins vite que les combattants.
            // Sa hauteur suit ses proportions, et la ligne du sol reste en y = 0 (même rapport que DECOR_Y).
            float largeurDecor = CameraCombat.largeurDecor(largeurVue, Physique.LARGEUR_ARENE);
            float hauteurDecor = largeurDecor * DECOR_HAUTEUR / WORLD_WIDTH;
            float centreCamera = (minCameraX + maxCameraX) / 2f;
            float xDecor = cameraX - largeurDecor / 2f
                    + CameraCombat.decalageParallaxe(cameraX, centreCamera, CameraCombat.FACTEUR_PARALLAXE);
            float yDecor = hauteurDecor * DECOR_Y / DECOR_HAUTEUR;
            spriteBatch.setProjectionMatrix(camera.combined);
            spriteBatch.begin();
            spriteBatch.draw(image, xDecor, yDecor, largeurDecor, hauteurDecor);
            spriteBatch.end();
        }

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        if (decor == null) {
            shapeRenderer.setColor(COULEUR_SOL);
            shapeRenderer.rect(0, 0, WORLD_WIDTH, HAUTEUR_SOL);
        }
        shapeRenderer.end();
        if (ticksPreparation > 0) {
            dessinerZoneSpeciale(lanceurCinematique == 0 ? j1 : j2);
        }

        spriteBatch.setProjectionMatrix(camera.combined);
        spriteBatch.begin();

        // Rendu J1
        TextureRegion reg1 = ticksPreparation > 0 && lanceurCinematique == 0
                ? animJ1.imageSpecial(AnimationsCombattant.DUREE_SPECIAL - ticksPreparation)
                : animJ1.image(j1, ticksDansLEtat[0], chocRecu[0], match.estFini() && match.vainqueur() == Camp.J1);
        dessinerCombattant(spriteBatch, reg1, j1);

        // Rendu J2 (teinte alternative)
        TextureRegion reg2 = ticksPreparation > 0 && lanceurCinematique == 1
                ? animJ2.imageSpecial(AnimationsCombattant.DUREE_SPECIAL - ticksPreparation)
                : animJ2.image(j2, ticksDansLEtat[1], chocRecu[1], match.estFini() && match.vainqueur() == Camp.J2);
        // Teinte seulement si les deux joueurs ont le même dieu (pour les distinguer)
        spriteBatch.setColor(DOSSIERS[0].equals(DOSSIERS[1]) ? TEINTE_J2 : Color.WHITE);
        dessinerCombattant(spriteBatch, reg2, j2);
        spriteBatch.setColor(Color.WHITE);
        spriteBatch.end();

        // Le HUD et les textes ne zooment pas et ne tremblent pas : caméra fixe, l'écran va de 0 à WORLD_WIDTH
        spriteBatch.setProjectionMatrix(cameraHud.combined);
        spriteBatch.begin();

        hud.mettreAJour(delta, j1, j2, match.points(Camp.J1), match.points(Camp.J2));
        hud.dessiner(spriteBatch, 0, WORLD_WIDTH, WORLD_HEIGHT);

        String texteChrono = String.valueOf(match.secondesRestantes());
        mesureTexte.setText(font, texteChrono);
        font.draw(spriteBatch, texteChrono, WORLD_WIDTH / 2f - mesureTexte.width / 2f, CHRONO_Y);

        mesureTexte.setText(font, annonce);
        font.draw(spriteBatch, annonce, WORLD_WIDTH / 2f - mesureTexte.width / 2f, ANNONCE_Y);

        spriteBatch.end();

        if (ticksCinematique > 0) {
            Cinematique cinematique = cinematiques[lanceurCinematique];
            int ecoule = cinematique.nombreImages() * TICKS_PAR_IMAGE_CINEMATIQUE - ticksCinematique;
            Texture imageCin = cinematique.image(ecoule / TICKS_PAR_IMAGE_CINEMATIQUE);
            shapeRenderer.setProjectionMatrix(cameraHud.combined);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(Color.BLACK);
            shapeRenderer.rect(0, 0, WORLD_WIDTH, WORLD_HEIGHT);
            shapeRenderer.end();
            spriteBatch.begin();
            spriteBatch.draw(imageCin, WORLD_WIDTH / 2f - VIEWPORT_WIDTH / 2f, 0, VIEWPORT_WIDTH, WORLD_HEIGHT);
            spriteBatch.end();
            return;
        }

        if (debugVisible) {
            // Boîtes et texte avec la caméra du combat : le texte reste collé aux combattants
            // quand la caméra bouge ou zoome, et tremble avec eux
            shapeRenderer.setProjectionMatrix(camera.combined);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            renduDebug.dessinerBoites(shapeRenderer, j1, j2);
            shapeRenderer.end();

            spriteBatch.setProjectionMatrix(camera.combined);
            spriteBatch.begin();
            float gaucheVue = camera.position.x - largeurVue / 2f;
            float hautVue = camera.position.y + hauteurVue / 2f;
            renduDebug.dessinerTexte(spriteBatch, font, match, gaucheVue, hautVue, j1, j2);
            spriteBatch.end();
        }

        if (enPause) {
            shapeRenderer.setProjectionMatrix(cameraHud.combined);
            spriteBatch.setProjectionMatrix(cameraHud.combined);
            ecranPause.dessiner(spriteBatch, shapeRenderer, font, WORLD_WIDTH, WORLD_HEIGHT);
        }
    }

    /**
     * Pause (#37) : Échap ou Start la met ou l'enlève. En pause : Entrée ou A recommence le match,
     * Retour arrière ou B ramène au titre. Pas de pause pendant le spécial ni après la fin du match.
     */
    private void reagirAuxCommandes() {
        commandes.lire();
        if (enPause) {
            if (commandes.pause()) {
                enPause = false;
                if (musique != null) {
                    musique.play();
                }
            } else if (commandes.valider()) {
                nouveauMatch();
                if (musique != null) {
                    musique.play();
                }
            } else if (commandes.retour()) {
                navigation.allerAuTitre();
            }
        } else if (commandes.pause() && !match.estFini() && ticksPreparation == 0 && ticksCinematique == 0) {
            enPause = true;
            if (musique != null) {
                musique.pause();
            }
        }
    }

    /** Après la fin du match, on laisse le gagnant se montrer, puis l'écran de victoire. */
    private void attendreLEcranDeVictoire(float delta) {
        if (!match.estFini() || victoireDemandee) {
            return;
        }
        tempsDepuisFinMatch += delta;
        if (tempsDepuisFinMatch < DELAI_ECRAN_VICTOIRE) {
            return;
        }
        victoireDemandee = true;
        Camp vainqueur = match.vainqueur();
        if (vainqueur == null) {
            navigation.afficherVictoire(null, null);
        } else {
            int i = vainqueur == Camp.J1 ? 0 : 1;
            Combattant gagnant = i == 0 ? combattant1 : combattant2;
            navigation.afficherVictoire(gagnant.statistiques().nom(), DOSSIERS[i]);
        }
    }

    /** Ouvre l'éditeur de boîtes sur les coups du personnage. Si son fichier est illisible, on reste en combat. */
    private void ouvrirLEditeur() {
        try {
            editeurBoites = new EditeurBoites(DOSSIERS);
        } catch (RuntimeException erreur) {
            Gdx.app.error("EditeurBoites", "impossible d'ouvrir l'éditeur : " + erreur.getMessage());
        }
    }

    private void rendreLEditeur() {
        editeurBoites.render();
        if (editeurBoites.estTermine()) {
            editeurBoites.dispose();
            editeurBoites = null;
            // l'éditeur a changé la zone d'affichage : on remet celle du combat
            viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
            viewportHud.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        viewportHud.update(width, height, true);
    }

    @Override public void pause() {}
    @Override public void resume() {}

    @Override
    public void hide() {
        if (musique != null) {
            musique.stop();
        }
    }

    @Override
    public void dispose() {
        if (editeurBoites != null) {
            editeurBoites.dispose();
        }
        if (animJ1 != null) {
            animJ1.dispose();
        } 
        if (animJ2 != null) {
            animJ2.dispose();
        }
        shapeRenderer.dispose();
        spriteBatch.dispose();
        font.dispose();
        if (sons != null) {
            sons.dispose();
        }
        if (decor != null) {
            for (Texture image : decor) {
                image.dispose();
            }
        }
        for (Cinematique cinematique : cinematiques) {
            if (cinematique != null) {
                cinematique.dispose();
            }
        }
        if (hud != null) {
            hud.dispose();
        }
        if (musique != null) {
            musique.dispose();
        }
    }
}