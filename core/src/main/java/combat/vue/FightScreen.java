package combat.vue;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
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
import combat.combattant.*;
import combat.coup.Coup;
import combat.coup.FrameData;
import combat.coup.Hauteur;
import combat.inputs.EntreeJeu;
import combat.moteur.*;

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
    private static final float HAUTEUR_SOL = 20f;
    private static final Color TEINTE_J2 = new Color(0.6f, 0.95f, 1f, 1f);
    private static final Color COULEUR_VIE = new Color(0.2f, 0.8f, 0.2f, 1f);
    private static final float HUD_MARGE = 50f;
    private static final float HUD_Y = 640f;
    private static final float BARRE_VIE_LARGEUR = 400f;
    private static final float BARRE_VIE_HAUTEUR = 25f;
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
    private static final int TICKS_ANNONCE_SPECIAL = 60;
    private final boolean[] specialTenu = new boolean[2];
    private int ticksAnnonceSpecial;
    private String annonceSpecial = "";

    private static final String DOSSIER_CINEMATIQUE = "cinematiques/special/";
    private static final int TICKS_PAR_IMAGE_CINEMATIQUE = 3;
    private static final float VOLUME_SON_CINEMATIQUE = 0.8f;
    private Sound sonCinematique;
    private int imagesCinematique;
    private Texture ecranCinematique;
    private int imageCinematiqueAffichee = -1;
    private int ticksPreparation;
    private int ticksCinematique;
    private int lanceurCinematique;

    private static final int TICKS_COMBATTEZ = 60;
    private String annonce = "";
    private int ticksAvantEffacer;
    /** Mode debug (#18) : éteint au démarrage, F1 l'allume ou l'éteint. */
    private boolean debugVisible = false;
    private final RenduDebug renduDebug = new RenduDebug();

    /** Éditeur de boîtes (#32) : F2 dans le mode debug. Ouvert, il remplace le combat. */
    private EditeurBoites editeurBoites;

    private OrthographicCamera camera;
    private Viewport viewport;
    private ShapeRenderer shapeRenderer;
    private SpriteBatch spriteBatch;
    private BitmapFont font;
    private final GlyphLayout mesureTexte = new GlyphLayout();

    private SonsEtEffets sons;
    private Music musique;
    private Texture[] decor;
    private float tempsDecor;

    public FightScreen(Combattant p1, Combattant p2) {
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
        if (sonCinematique != null) {
            sonCinematique.stop();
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
                annonce = "Combattez !";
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
            case DEBOUT, MARCHE, VICTOIRE -> { }
        }
    }

    private void lancerSpecial(int i, Combattant lanceur, Combattant cible) {
        boolean tenu = lanceur.appuie(EntreeJeu.POING_LEGER) && lanceur.appuie(EntreeJeu.POING_MOYEN);
        boolean vientDeLancer = tenu && !specialTenu[i];
        specialTenu[i] = tenu;
        if (!vientDeLancer || match.phase() != Match.Phase.COMBAT || match.estGele()) {
            return;
        }
        lanceurCinematique = i;
        ticksPreparation = AnimationsCombattant.DUREE_SPECIAL;
    }

    private void apresAnimationSpecial() {
        if (imagesCinematique > 0) {
            ticksCinematique = imagesCinematique * TICKS_PAR_IMAGE_CINEMATIQUE;
            if (sonCinematique != null) {
                sonCinematique.play(VOLUME_SON_CINEMATIQUE);
            }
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
        boolean bloque = cible.subirCoup(special, lanceur);
        match.geler(special.frameData().hitstop());

        annonceSpecial = (i == 0 ? "J1" : "J2") + (bloque ? " : spécial bloqué !" : " : coup spécial !");
        annonce = annonceSpecial;
        ticksAnnonceSpecial = TICKS_ANNONCE_SPECIAL;

        int j = 1 - i;
        etatPrecedent[j] = cible.etat();
        ticksDansLEtat[j] = 0;
        chocRecu[j] = bloque ? null : new AnimationsCombattant.ChocRecu(special, null, true);
        if (sons != null) {
            if (bloque) sons.garde();
            else sons.impact(SonsEtEffets.Force.FORT);
        }
    }

    private static Coup coupSpecial(Combattant cible) {
        int degats = Math.round(PART_DE_VIE_SPECIAL * cible.vieMax());
        FrameData frameData = new FrameData(1, 1, 1, 60, 20, 20);
        return new Coup(frameData, degats, 60, Hauteur.MILIEU, new Boite(0, 0, 1, 1));
    }

    @Override
    public void show() {
        animJ1 = new AnimationsCombattant("poseidon", "zeus");
        animJ2 = new AnimationsCombattant("zeus", "poseidon");
        sons = new SonsEtEffets();
        chargerDecor();
        chargerCinematique();
        lancerMusique();

        camera = new OrthographicCamera();
        viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        shapeRenderer = new ShapeRenderer();

        spriteBatch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(ECHELLE_TEXTE);
    }

    private static FileHandle imageCinematique(int numero) {
        return Gdx.files.internal(DOSSIER_CINEMATIQUE + String.format("%03d.jpg", numero));
    }

    private void chargerCinematique() {
        while (imageCinematique(imagesCinematique).exists()) {
            imagesCinematique++;
        }
        if (imagesCinematique > 0) {
            Pixmap premiere = new Pixmap(imageCinematique(0));
            ecranCinematique = new Texture(premiere);
            premiere.dispose();
            ecranCinematique.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            imageCinematiqueAffichee = 0;
        }
        FileHandle son = Gdx.files.internal(DOSSIER_CINEMATIQUE + "son.wav");
        if (son.exists()) {
            sonCinematique = Gdx.audio.newSound(son);
        }
    }

    private void afficherImageCinematique(int numero) {
        if (numero == imageCinematiqueAffichee) return;
        Pixmap image = new Pixmap(imageCinematique(numero));
        ecranCinematique.draw(image, 0, 0);
        image.dispose();
        imageCinematiqueAffichee = numero;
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
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            nouveauMatch();
        }
        bouclePasFixe.avancer(delta);

        Gdx.gl.glClearColor(COULEUR_FOND.r, COULEUR_FOND.g, COULEUR_FOND.b, COULEUR_FOND.a);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        Combattant j1 = combattant1;
        Combattant j2 = combattant2;

        float targetX = (j1.x() + j2.x()) / 2f;
        float minCameraX = VIEWPORT_WIDTH / 2f;
        float maxCameraX = Physique.LARGEUR_ARENE - (VIEWPORT_WIDTH / 2f);

        camera.position.x = Math.max(minCameraX, Math.min(maxCameraX, targetX));
        camera.position.y = WORLD_HEIGHT / 2f;
        camera.update();
        float gaucheEcran = camera.position.x - WORLD_WIDTH / 2f;

        if (decor != null) {
            tempsDecor += delta;
            Texture image = decor[(int) (tempsDecor * IMAGES_DECOR_PAR_SECONDE) % IMAGES_DECOR];
            spriteBatch.setProjectionMatrix(camera.combined);
            spriteBatch.begin();
            spriteBatch.draw(image, gaucheEcran, DECOR_Y, WORLD_WIDTH, DECOR_HAUTEUR);
            spriteBatch.end();
        }

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        if (decor == null) {
            shapeRenderer.setColor(COULEUR_SOL);
            shapeRenderer.rect(0, 0, WORLD_WIDTH, HAUTEUR_SOL);
        }
        shapeRenderer.setColor(COULEUR_VIE);
        float vieJ1Width = BARRE_VIE_LARGEUR * Math.max(0, (float) j1.vie() / j1.vieMax());
        shapeRenderer.rect(gaucheEcran + HUD_MARGE, HUD_Y, vieJ1Width, BARRE_VIE_HAUTEUR);

        float vieJ2Width = BARRE_VIE_LARGEUR * Math.max(0, (float) j2.vie() / j2.vieMax());
        shapeRenderer.rect(gaucheEcran + WORLD_WIDTH - HUD_MARGE - vieJ2Width, HUD_Y, vieJ2Width, BARRE_VIE_HAUTEUR);
        shapeRenderer.end();

        spriteBatch.setProjectionMatrix(camera.combined);
        spriteBatch.begin();
        
        // Rendu J1
        TextureRegion reg1 = ticksPreparation > 0 && lanceurCinematique == 0
                ? animJ1.imageSpecial(AnimationsCombattant.DUREE_SPECIAL - ticksPreparation)
                : animJ1.image(j1, ticksDansLEtat[0], chocRecu[0], match.estFini() && match.vainqueur() == Camp.J1);
        float taille1 = AnimationsCombattant.TAILLE_IMAGE * ECHELLE;
        float ancreX1 = AnimationsCombattant.ANCRE_X * ECHELLE;
        float y1 = j1.y() - AnimationsCombattant.ANCRE_Y * ECHELLE;
        if (j1.regardeVersDroite()) {
            spriteBatch.draw(reg1, j1.x() - ancreX1, y1, taille1, taille1);
        } else {
            spriteBatch.draw(reg1, j1.x() + ancreX1, y1, -taille1, taille1);
        }

        // Rendu J2 (teinte alternative)
        TextureRegion reg2 = ticksPreparation > 0 && lanceurCinematique == 1
                ? animJ2.imageSpecial(AnimationsCombattant.DUREE_SPECIAL - ticksPreparation)
                : animJ2.image(j2, ticksDansLEtat[1], chocRecu[1], match.estFini() && match.vainqueur() == Camp.J2);
        float taille2 = AnimationsCombattant.TAILLE_IMAGE * ECHELLE;
        float ancreX2 = AnimationsCombattant.ANCRE_X * ECHELLE;
        float y2 = j2.y() - AnimationsCombattant.ANCRE_Y * ECHELLE;

        spriteBatch.setColor(TEINTE_J2);
        if (j2.regardeVersDroite()) {
            spriteBatch.draw(reg2, j2.x() - ancreX2, y2, taille2, taille2);
        } else {
            spriteBatch.draw(reg2, j2.x() + ancreX2, y2, -taille2, taille2);
        }
        spriteBatch.setColor(Color.WHITE);

        String texteChrono = String.valueOf(match.secondesRestantes());
        mesureTexte.setText(font, texteChrono);
        font.draw(spriteBatch, texteChrono, camera.position.x - mesureTexte.width / 2f, CHRONO_Y);

        mesureTexte.setText(font, annonce);
        font.draw(spriteBatch, annonce, camera.position.x - mesureTexte.width / 2f, ANNONCE_Y);

        spriteBatch.end();

        if (ticksCinematique > 0) {
            int ecoule = imagesCinematique * TICKS_PAR_IMAGE_CINEMATIQUE - ticksCinematique;
            afficherImageCinematique(Math.min(imagesCinematique - 1, ecoule / TICKS_PAR_IMAGE_CINEMATIQUE));
            Texture imageCin = ecranCinematique;
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(Color.BLACK);
            shapeRenderer.rect(gaucheEcran, 0, WORLD_WIDTH, WORLD_HEIGHT);
            shapeRenderer.end();
            spriteBatch.begin();
            spriteBatch.draw(imageCin, camera.position.x - VIEWPORT_WIDTH / 2f, 0, VIEWPORT_WIDTH, WORLD_HEIGHT);
            spriteBatch.end();
            return;
        }

        if (debugVisible) {
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            renduDebug.dessinerBoites(shapeRenderer, j1, j2);
            shapeRenderer.end();

            spriteBatch.begin();
            renduDebug.dessinerTexte(spriteBatch, font, match, gaucheEcran, j1, j2);
            spriteBatch.end();
        }
    }

    /** Ouvre l'éditeur de boîtes sur les coups de Poséidon. Si son fichier est illisible, on reste en combat. */
    private void ouvrirLEditeur() {
        try {
            editeurBoites = new EditeurBoites("poseidon");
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
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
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
        if (ecranCinematique != null) {
            ecranCinematique.dispose();
        }
        if (sonCinematique != null) {
            sonCinematique.dispose();
        }
        if (musique != null) {
            musique.dispose();
        }
    }
}