// EcranMenu.java — issue #37
// Package : combat.vue.ecrans
// Rôle : ce qu'ont en commun l'écran titre et l'écran de victoire (patron de méthode)
package combat.vue.ecrans;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.FitViewport;

/**
 * Un écran de menu : le décor assombri en fond, du texte, et des commandes au clavier ou à la
 * manette.
 *
 * <p><b>Patron de méthode</b> : {@link #render(float)} déroule toujours les mêmes étapes (lire
 * les commandes, réagir, effacer, dessiner le fond, dessiner le contenu), et chaque écran ne
 * remplit que ce qui change : {@link #reagir(CommandesMenu)} et {@link #dessinerContenu()}.</p>
 */
public abstract class EcranMenu implements Screen {

    /** Largeur de l'écran, en pixels du monde (comme le combat). */
    protected static final float LARGEUR = 1600;
    /** Hauteur de l'écran, en pixels du monde. */
    protected static final float HAUTEUR = 720;
    /** Le doré des titres. */
    protected static final Color DORE = new Color(1f, 0.82f, 0.3f, 1f);

    private static final String FOND = "decors/manoir/00.jpg";
    private static final float LUMIERE_FOND = 0.35f;

    /** Pour changer d'écran (titre, combat, victoire). */
    protected final NavigationEcrans navigation;
    /** Le lot de dessin, ouvert pendant {@link #dessinerContenu()}. */
    protected SpriteBatch lot;
    /** La police des textes. */
    protected BitmapFont police;
    /** Depuis combien de temps l'écran est affiché, en secondes (pour les clignotements). */
    protected float temps;

    private final GlyphLayout mesure = new GlyphLayout();
    private final CommandesMenu commandes = new CommandesMenu();
    private OrthographicCamera camera;
    private FitViewport vue;
    private Texture fond;

    /**
     * Crée l'écran.
     *
     * @param navigation pour changer d'écran
     */
    protected EcranMenu(NavigationEcrans navigation) {
        this.navigation = navigation;
    }

    /**
     * Ce que fait l'écran quand on appuie sur une commande.
     *
     * @param commandes les commandes de cette image (valider, retour, pause)
     */
    protected abstract void reagir(CommandesMenu commandes);

    /** Dessine le contenu de l'écran, par-dessus le fond. Le lot est déjà ouvert. */
    protected abstract void dessinerContenu();

    /** Charge les images propres à l'écran (appelée une fois, à l'affichage). */
    protected void charger() {
        // rien par défaut
    }

    /** Libère les images propres à l'écran. */
    protected void liberer() {
        // rien par défaut
    }

    @Override
    public void show() {
        camera = new OrthographicCamera();
        vue = new FitViewport(LARGEUR, HAUTEUR, camera);
        vue.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
        lot = new SpriteBatch();
        police = new BitmapFont();
        if (Gdx.files.internal(FOND).exists()) {
            fond = new Texture(FOND);
        }
        charger();
    }

    @Override
    public final void render(float delta) {
        temps += delta;
        commandes.lire();
        reagir(commandes);

        Gdx.gl.glClearColor(0.05f, 0.05f, 0.08f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        camera.update();
        lot.setProjectionMatrix(camera.combined);
        lot.begin();
        if (fond != null) {
            lot.setColor(LUMIERE_FOND, LUMIERE_FOND, LUMIERE_FOND, 1f);
            lot.draw(fond, 0, 0, LARGEUR, HAUTEUR);
            lot.setColor(Color.WHITE);
        }
        dessinerContenu();
        lot.end();
    }

    /**
     * Écrit un texte centré horizontalement.
     *
     * @param texte le texte
     * @param y la hauteur de la ligne (le haut des lettres), en pixels du monde
     * @param echelle la taille (1 = police de base)
     * @param couleur la couleur
     */
    protected void texteCentre(String texte, float y, float echelle, Color couleur) {
        police.getData().setScale(echelle);
        police.setColor(couleur);
        mesure.setText(police, texte);
        police.draw(lot, texte, (LARGEUR - mesure.width) / 2f, y);
        police.setColor(Color.WHITE);
    }

    /**
     * Dessine une image centrée sur un point, à une hauteur donnée (la largeur suit les proportions).
     *
     * @param image l'image
     * @param cx x du centre
     * @param cy y du centre
     * @param hauteur la hauteur voulue, en pixels du monde
     */
    protected void imageCentree(Texture image, float cx, float cy, float hauteur) {
        float largeur = hauteur * image.getWidth() / image.getHeight();
        lot.draw(image, cx - largeur / 2f, cy - hauteur / 2f, largeur, hauteur);
    }

    /**
     * Une valeur qui va et vient entre 0,35 et 1 : pour faire clignoter doucement un texte.
     *
     * @return l'opacité du moment
     */
    protected float clignotement() {
        return 0.675f + 0.325f * (float) Math.sin(temps * Math.PI * 2 * 0.8);
    }

    @Override
    public void resize(int width, int height) {
        vue.update(width, height, true);
    }

    @Override
    public void pause() {
        // rien : le jeu n'est pas en pause quand la fenêtre perd le focus
    }

    @Override
    public void resume() {
        // rien
    }

    @Override
    public void hide() {
        // rien : l'écran est libéré par JeuCombat quand on en change
    }

    @Override
    public void dispose() {
        liberer();
        if (lot != null) {
            lot.dispose();
        }
        if (police != null) {
            police.dispose();
        }
        if (fond != null) {
            fond.dispose();
        }
    }
}
