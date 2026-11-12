// FightScreen.java — issue #17, #20
// Package : combat.vue
// Rôle : écran de combat : fait avancer le match et le dessine en rectangles
package combat.vue;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import combat.collision.Boite;
import combat.collision.DetecteurCollisions;
import combat.combattant.Combattant;
import combat.combattant.Physique;
import combat.moteur.BouclePasFixe;
import combat.moteur.Camp;
import combat.moteur.CauseFinRound;
import combat.moteur.EcouteurMatch;
import combat.moteur.Match;
import combat.moteur.ResultatRound;

/**
 * Écran de combat : fait avancer le match à pas fixe et le dessine en rectangles (sol, corps,
 * hitbox active, barres de vie, chrono, annonces).
 */
public class FightScreen implements Screen {

    private Match match;
    private BouclePasFixe bouclePasFixe;

    // Les deux combattants : l'écran a besoin de leurs boîtes (hitbox), que le Match ne connaît pas
    private final Combattant combattant1;
    private final Combattant combattant2;

    /** Durée d'affichage de « Combattez ! », en ticks (1 seconde). */
    private static final int TICKS_COMBATTEZ = 60;

    // Le texte annoncé au milieu de l'écran (« Round 1 », « K.O. ! »…), mis à jour par l'écouteur
    private String annonce = "";
    private int ticksAvantEffacer;
    private final GlyphLayout mesureTexte = new GlyphLayout();

    private OrthographicCamera camera;
    private Viewport viewport;
    private ShapeRenderer shapeRenderer;

    private SpriteBatch spriteBatch;
    private BitmapFont font;

    private static final float WORLD_WIDTH = 1600;
    private static final float WORLD_HEIGHT = 720;

    private static final float VIEWPORT_WIDTH = 1280f;
    private static final float VIEWPORT_HEIGHT = 720f;

    public FightScreen(Combattant p1, Combattant p2) {
        this.combattant1 = p1;
        this.combattant2 = p2;

        // Le Match reçoit l'étape des collisions (#15) : coups qui touchent, hitstop, pushbox
        this.match = new Match(p1, p2, () -> DetecteurCollisions.resoudre(p1, p2));

        // Patron Observateur (#11) : le Match prévient l'écran, qui change seulement son texte
        match.ajouterEcouteur(new EcouteurMatch() {
            @Override
            public void debutRound(int numero) {
                annoncer("Round " + numero, 0);
            }

            @Override
            public void debutCombat() {
                annoncer("Combattez !", TICKS_COMBATTEZ);
            }

            @Override
            public void finRound(ResultatRound resultat) {
                if (resultat.estNul()) {
                    annoncer("Round nul", 0);
                } else if (resultat.cause() == CauseFinRound.KO) {
                    annoncer("K.O. !", 0);
                } else {
                    annoncer("Temps écoulé : " + resultat.vainqueur() + " gagne le round", 0);
                }
            }

            @Override
            public void finMatch(Camp vainqueur) {
                if (vainqueur == null) {
                    annoncer("Match nul", 0);
                    return;
                }
                annoncer(vainqueur + " gagne le match !", 0);
                // Le gagnant prend la pose (état Victoire, #12)
                (vainqueur == Camp.J1 ? p1 : p2).gagner();
            }
        });

        this.bouclePasFixe = new BouclePasFixe(() -> {
            match.tick();
            // « Combattez ! » s'efface tout seul au bout d'une seconde
            if (ticksAvantEffacer > 0) {
                ticksAvantEffacer--;
                if (ticksAvantEffacer == 0) {
                    annonce = "";
                }
            }
        });
    }

    /**
     * Change le texte annoncé au milieu de l'écran.
     *
     * @param texte le texte à afficher
     * @param dureeTicks durée avant de l'effacer, ou 0 pour le garder jusqu'à la prochaine annonce
     */
    private void annoncer(String texte, int dureeTicks) {
        annonce = texte;
        ticksAvantEffacer = dureeTicks;
    }

    @Override
    public void show() {
        camera = new OrthographicCamera();
        viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        shapeRenderer = new ShapeRenderer();

        spriteBatch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(2.5f);
    }

    @Override
    public void render(float delta) {
        bouclePasFixe.avancer(delta);

        Gdx.gl.glClearColor(0.15f, 0.15f, 0.2f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        Combattant j1 = combattant1;
        Combattant j2 = combattant2;

        float targetX = (j1.x() + j2.x()) / 2f;

        float minCameraX = VIEWPORT_WIDTH / 2f;
        float maxCameraX = Physique.LARGEUR_ARENE - (VIEWPORT_WIDTH / 2f);

        camera.position.x = Math.max(minCameraX, Math.min(maxCameraX, targetX));
        camera.position.y = VIEWPORT_HEIGHT / 2f;
        camera.update();

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Sol
        shapeRenderer.setColor(0.3f, 0.3f, 0.3f, 1f);
        shapeRenderer.rect(0, 0, WORLD_WIDTH, 20);

        // Combattant 1 (Rouge)
        shapeRenderer.setColor(0.8f, 0.2f, 0.2f, 1f);
        shapeRenderer.rect(j1.x() - j1.largeurCorps() / 2f, j1.y(), j1.largeurCorps(), j1.hauteurCorps());

        // Combattant 2 (Bleu)
        shapeRenderer.setColor(0.2f, 0.2f, 0.8f, 1f);
        shapeRenderer.rect(j2.x() - j2.largeurCorps() / 2f, j2.y(), j2.largeurCorps(), j2.hauteurCorps());

        // Hitbox active (jaune), seulement pendant l'actif d'un coup
        for (Combattant c : new Combattant[] {j1, j2}) {
            Boite hitbox = c.hitboxActive();
            if (hitbox != null) {
                shapeRenderer.setColor(1f, 0.9f, 0.1f, 1f);
                shapeRenderer.rect(hitbox.x(), hitbox.y(), hitbox.largeur(), hitbox.hauteur());
            }
        }

        // Barres de vie (fond ou cadre optionnel, puis barres dynamiques)
        float barreMaxWidth = 400f;

        // J1 Vie
        shapeRenderer.setColor(0.2f, 0.8f, 0.2f, 1f);
        float vieJ1Width = barreMaxWidth * Math.max(0, (float) j1.vie() / j1.vieMax());
        shapeRenderer.rect(50, 640, vieJ1Width, 25);

        // J2 Vie
        float vieJ2Width = barreMaxWidth * Math.max(0, (float) j2.vie() / j2.vieMax());
        shapeRenderer.rect(WORLD_WIDTH - 50 - barreMaxWidth, 640, vieJ2Width, 25);

        shapeRenderer.end();

        // Rendu du texte (chrono)
        spriteBatch.setProjectionMatrix(camera.combined);
        spriteBatch.begin();

        String texteChrono = String.valueOf(match.secondesRestantes());
        font.draw(spriteBatch, texteChrono, WORLD_WIDTH / 2f - 20f, 675f);

        // L'annonce, centrée sur ce que voit la caméra
        mesureTexte.setText(font, annonce);
        font.draw(spriteBatch, annonce, camera.position.x - mesureTexte.width / 2f, 420f);

        spriteBatch.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        shapeRenderer.dispose();
        spriteBatch.dispose();
        font.dispose();
    }
}