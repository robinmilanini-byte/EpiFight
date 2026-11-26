// EditeurBoites.java — issue #32
// Package : combat.vue
// Rôle : éditeur de hitbox dans le mode debug : on trace la boîte d'un coup sur son image, on enregistre
package combat.vue;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Disposable;
import combat.collision.Boite;
import combat.collision.ConversionImage;
import combat.collision.ConversionImage.RectanglePixels;
import combat.combattant.Physique;
import combat.coup.CoupsNormaux;
import combat.coup.FichierCoups;
import combat.inputs.EntreeJeu;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * L'éditeur de boîtes (issue #32), ouvert depuis le mode debug avec F2.
 *
 * <p>Il montre en grand une image de la planche d'un coup, et on y trace la hitbox à la souris.
 * Il écrit ensuite les valeurs 10 à 13 de la ligne du coup dans {@code coups.properties}
 * (voir {@code docs/format-combattant.md}) : le jeu les lira au prochain lancement.
 * Tab passe d'un dieu à l'autre ; l'image d'impact proposée au départ est celle du dieu
 * (clé {@code impact.<bouton>} de son {@code animations.properties}).</p>
 *
 * <p>Ce n'est pas un {@code Screen} : l'écran de combat lui passe la main tant qu'il est
 * ouvert, sans recharger ses images ni sa musique. Toute la logique du fichier et des
 * pixels est dans {@link FichierCoups} et {@link ConversionImage}, qui sont testées ;
 * cette classe ne fait que le dessin et la souris.</p>
 */
public final class EditeurBoites implements Disposable {

    /** Un coup qu'on peut éditer : sa clé dans le fichier et le bouton qui le déclenche. */
    private record CoupEditable(String cle, EntreeJeu bouton) {
    }

    private enum Geste {
        AUCUN, TRACER, DEPLACER
    }

    /** Ce qu'on sait d'un dieu : son fichier de coups, ses hitbox, ses images d'impact et ses planches. */
    private static final class Dieu {
        private final String dossier;
        private final String chemin;
        private String texte;
        private final Map<String, Boite> dansLeFichier = new HashMap<>();
        private final Map<EntreeJeu, Integer> imagesImpact = new EnumMap<>(EntreeJeu.class);
        private final Map<String, TextureRegion[]> imagesParPlanche = new HashMap<>();

        private Dieu(String dossier) {
            this.dossier = dossier;
            this.chemin = "combattants/" + dossier + "/coups.properties";
        }
    }

    private static final String[] POSITIONS = {"debout", "accroupi", "saute"};
    private static final int IMAGES_PAR_PLANCHE = 9;
    private static final int IMAGES_PAR_LIGNE = 3;
    private static final String FICHIER_ANIMATIONS = "animations.properties";

    /** Un pixel de l'image vaut ceci dans le monde : le même calcul que l'écran de combat. */
    private static final float ECHELLE = Physique.HAUTEUR_DEBOUT / AnimationsCombattant.HAUTEUR_DESSIN;

    private static final ConversionImage CONVERSION = new ConversionImage(
            AnimationsCombattant.ANCRE_X, AnimationsCombattant.ANCRE_Y, ECHELLE, AnimationsCombattant.TAILLE_IMAGE);

    /** Une boîte plus petite que ça (en pixels de l'image) est un simple clic, pas un tracé. */
    private static final float TAILLE_MINIMALE_PIXELS = 2f;

    private static final Color FOND = new Color(0.12f, 0.12f, 0.15f, 1f);
    private static final Color FOND_IMAGE = new Color(0.25f, 0.27f, 0.32f, 1f);
    private static final Color REMPLISSAGE = new Color(1f, 0.1f, 0.1f, 0.30f);
    private static final Color LIGNE_REPERE = new Color(0f, 0.9f, 0.9f, 0.8f);

    private final List<Dieu> dieux = new ArrayList<>();
    private final List<CoupEditable> coups = new ArrayList<>();
    private final List<Texture> textures = new ArrayList<>();

    /** Les hitbox du dieu affiché modifiées et pas encore enregistrées (on ne change de dieu qu'une fois vide). */
    private final Map<String, Boite> modifiees = new HashMap<>();

    private final OrthographicCamera camera = new OrthographicCamera();
    private final ShapeRenderer formes = new ShapeRenderer();
    private final SpriteBatch lot = new SpriteBatch();
    private final BitmapFont police = new BitmapFont();

    private int indexDieu;
    private int indexCoup;
    private int indexImage;
    private String message = "";
    private boolean sortieDemandee;
    private boolean termine;

    private Geste geste = Geste.AUCUN;
    private float departPixelX;
    private float departPixelY;
    private Boite boiteAuDepart;
    private Boite apercu;

    // Position de l'image à l'écran, recalculée à chaque image du jeu
    private float imageX;
    private float imageY;
    private float zoom = 1f;

    /**
     * Ouvre l'éditeur sur les coups d'un ou de plusieurs dieux.
     *
     * @param dossiers les dossiers des dieux dans {@code assets/combattants/}, par exemple
     *        {@code poseidon} et {@code zeus} ; l'éditeur s'ouvre sur le premier
     * @throws IllegalArgumentException si aucun dossier n'est donné, ou si un fichier est
     *         illisible ou incomplet (le message dit où)
     */
    public EditeurBoites(String... dossiers) {
        try {
            if (dossiers.length == 0) {
                throw new IllegalArgumentException("l'éditeur de boîtes a besoin d'au moins un dieu");
            }
            for (EntreeJeu bouton : CoupsNormaux.BOUTONS) {
                for (String position : POSITIONS) {
                    coups.add(new CoupEditable(bouton.name().toLowerCase(Locale.ROOT) + "." + position, bouton));
                }
            }
            for (String dossier : dossiers) {
                dieux.add(lireLeDieu(dossier));
            }
            indexImage = imageImpact(coupCourant().bouton());
        } catch (RuntimeException erreur) {
            dispose();                               // les outils de dessin sont déjà créés : on les libère
            throw erreur;
        }
        message = "Choisis un coup (Haut/Bas), puis trace sa hitbox sur l'image.";
    }

    /**
     * L'utilisateur a quitté l'éditeur : l'écran de combat reprend la main.
     *
     * @return vrai quand l'éditeur est terminé
     */
    public boolean estTermine() {
        return termine;
    }

    /** Une image du jeu : touches, souris, dessin. */
    public void render() {
        calculerLaPlace();
        gererLesTouches();
        gererLaSouris();
        dessiner();
    }

    // --- touches ---

    private void gererLesTouches() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            quitter();
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.TAB)) {
            changerDeDieu();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            changerDeCoup(1);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            changerDeCoup(-1);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) {
            changerDImage(1);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT)) {
            changerDImage(-1);
        }
        boolean ctrl = Gdx.input.isKeyPressed(Input.Keys.CONTROL_LEFT) || Gdx.input.isKeyPressed(Input.Keys.CONTROL_RIGHT);
        if (ctrl && Gdx.input.isKeyJustPressed(Input.Keys.S)) {
            enregistrer();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.DEL) || Gdx.input.isKeyJustPressed(Input.Keys.FORWARD_DEL)) {
            annulerLaModification();
        }
    }

    private void quitter() {
        if (!modifiees.isEmpty() && !sortieDemandee) {
            sortieDemandee = true;
            message = modifiees.size() + " coup(s) modifié(s) pas enregistré(s) : Ctrl+S pour enregistrer, Echap pour quitter quand même.";
            return;
        }
        termine = true;
    }

    private void changerDeDieu() {
        if (geste != Geste.AUCUN || dieux.size() < 2) {
            return;
        }
        if (!modifiees.isEmpty()) {
            message = "Ctrl+S pour enregistrer ou Suppr pour annuler, avant de changer de dieu.";
            return;
        }
        sortieDemandee = false;
        indexDieu = (indexDieu + 1) % dieux.size();
        indexImage = imageImpact(coupCourant().bouton());      // l'image d'impact n'est pas la même d'un dieu à l'autre
        message = "";
    }

    private void changerDeCoup(int pas) {
        if (geste != Geste.AUCUN) {
            return;
        }
        sortieDemandee = false;
        indexCoup = Math.floorMod(indexCoup + pas, coups.size());
        indexImage = imageImpact(coupCourant().bouton());      // on revient sur l'image du coup qui touche
        message = "";
    }

    private void changerDImage(int pas) {
        if (geste != Geste.AUCUN) {
            return;
        }
        indexImage = Math.max(0, Math.min(IMAGES_PAR_PLANCHE - 1, indexImage + pas));
    }

    private void annulerLaModification() {
        if (modifiees.remove(coupCourant().cle()) != null) {
            sortieDemandee = false;
            message = "Modification annulée : la hitbox du fichier est revenue.";
        }
    }

    // --- souris ---

    private void gererLaSouris() {
        float pixelX = pixelDeLImageX(Gdx.input.getX());
        float pixelY = pixelDeLImageY(Gdx.graphics.getHeight() - Gdx.input.getY());

        if (geste == Geste.AUCUN && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT) && dansLImage(pixelX, pixelY)) {
            commencerUnGeste(pixelX, pixelY);
        } else if (geste != Geste.AUCUN && Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {
            mettreAJourLApercu(pixelX, pixelY);
        } else if (geste != Geste.AUCUN) {
            terminerLeGeste();                                   // le bouton vient d'être relâché
        }
    }

    private void commencerUnGeste(float pixelX, float pixelY) {
        departPixelX = limiter(pixelX);
        departPixelY = limiter(pixelY);
        boiteAuDepart = boiteCourante();
        RectanglePixels existante = CONVERSION.versPixels(boiteAuDepart);
        boolean surLaBoite = pixelX >= existante.gauche() && pixelX <= existante.gauche() + existante.largeur()
                && pixelY >= existante.haut() && pixelY <= existante.haut() + existante.hauteur();
        geste = surLaBoite ? Geste.DEPLACER : Geste.TRACER;      // dans la boîte : on la déplace, sinon on en trace une
        apercu = boiteAuDepart;
        sortieDemandee = false;
    }

    private void mettreAJourLApercu(float pixelX, float pixelY) {
        float x = limiter(pixelX);
        float y = limiter(pixelY);
        if (geste == Geste.TRACER) {
            apercu = CONVERSION.versBoite(departPixelX, departPixelY, x, y);
        } else {
            // déplacement : de combien de pixels la souris a bougé depuis le début du geste
            float versLaDroite = (x - departPixelX) * ECHELLE;
            float versLeHaut = -(y - departPixelY) * ECHELLE;     // dans l'image y descend, dans la Boite y monte
            apercu = new Boite(boiteAuDepart.x() + versLaDroite, boiteAuDepart.y() + versLeHaut,
                    boiteAuDepart.largeur(), boiteAuDepart.hauteur());
        }
    }

    private void terminerLeGeste() {
        boolean assezGrande = apercu.largeur() / ECHELLE >= TAILLE_MINIMALE_PIXELS
                && apercu.hauteur() / ECHELLE >= TAILLE_MINIMALE_PIXELS;
        if (assezGrande && !apercu.equals(boiteAuDepart)) {
            modifiees.put(coupCourant().cle(), apercu);
            message = "";
        }
        geste = Geste.AUCUN;
        apercu = null;
    }

    private float limiter(float pixel) {
        return Math.max(0f, Math.min(AnimationsCombattant.TAILLE_IMAGE, pixel));
    }

    private boolean dansLImage(float pixelX, float pixelY) {
        return pixelX >= 0 && pixelX <= AnimationsCombattant.TAILLE_IMAGE
                && pixelY >= 0 && pixelY <= AnimationsCombattant.TAILLE_IMAGE;
    }

    /** Un x de souris (en pixels de la fenêtre) devient un x dans l'image. */
    private float pixelDeLImageX(float sourisX) {
        return (sourisX - imageX) / zoom;
    }

    /** Un y de souris (en pixels de la fenêtre, vers le haut) devient un y dans l'image (vers le bas). */
    private float pixelDeLImageY(float sourisYVersLeHaut) {
        return (imageY + AnimationsCombattant.TAILLE_IMAGE * zoom - sourisYVersLeHaut) / zoom;
    }

    // --- fichier ---

    private void enregistrer() {
        if (modifiees.isEmpty()) {
            message = "Rien à enregistrer.";
            return;
        }
        Dieu dieu = dieuCourant();
        try {
            String nouveau = dieu.texte;
            for (Map.Entry<String, Boite> modification : modifiees.entrySet()) {
                nouveau = FichierCoups.remplacerHitbox(nouveau, modification.getKey(), modification.getValue());
            }
            FileHandle fichier = Gdx.files.local(dieu.chemin);
            fichier.writeString(nouveau, false, "UTF-8");
            int nombre = modifiees.size();
            dieu.texte = nouveau;
            modifiees.clear();
            relireLesHitbox(dieu);
            sortieDemandee = false;
            message = nombre + " coup(s) enregistré(s) dans " + dieu.chemin + " : relance le jeu pour les voir en combat.";
        } catch (RuntimeException erreur) {
            message = "Échec de l'enregistrement : " + erreur.getMessage();
        }
    }

    /** Lit les fichiers d'un dieu : ses coups, et ses images d'impact (animations.properties, facultatif). */
    private Dieu lireLeDieu(String dossier) {
        Dieu dieu = new Dieu(dossier);
        dieu.texte = Gdx.files.internal(dieu.chemin).readString("UTF-8");
        relireLesHitbox(dieu);

        FileHandle animations = Gdx.files.internal("combattants/" + dossier + "/" + FICHIER_ANIMATIONS);
        ImagesCles cles = animations.exists() ? ImagesCles.lire(animations.readString("UTF-8")) : ImagesCles.parDefaut();
        for (EntreeJeu bouton : CoupsNormaux.BOUTONS) {
            dieu.imagesImpact.put(bouton, cles.indice("impact." + bouton.name().toLowerCase(Locale.ROOT), impactParDefaut(bouton)));
        }
        return dieu;
    }

    private void relireLesHitbox(Dieu dieu) {
        dieu.dansLeFichier.clear();
        for (CoupEditable coup : coups) {
            dieu.dansLeFichier.put(coup.cle(), FichierCoups.lireHitbox(dieu.texte, coup.cle()));
        }
    }

    // --- état courant ---

    private Dieu dieuCourant() {
        return dieux.get(indexDieu);
    }

    private CoupEditable coupCourant() {
        return coups.get(indexCoup);
    }

    /** La boîte à montrer : le tracé en cours, sinon la version modifiée, sinon celle du fichier. */
    private Boite boiteCourante() {
        if (apercu != null) {
            return apercu;
        }
        String cle = coupCourant().cle();
        Boite modifiee = modifiees.get(cle);
        return modifiee != null ? modifiee : dieuCourant().dansLeFichier.get(cle);
    }

    // --- planches ---

    // À garder en phase avec AnimationsCombattant (planche de chaque bouton)
    private static String fichierDeLaPlanche(EntreeJeu bouton) {
        return switch (bouton) {
            case POING_LEGER -> "poing";
            case POING_MOYEN -> "poing_moyen";
            case POING_FORT -> "poing_fort";
            case PIED_LEGER -> "pied_leger";
            case PIED_MOYEN -> "pied_moyen";
            case PIED_FORT -> "pied_fort";
            default -> throw new IllegalArgumentException("pas un coup normal : " + bouton);
        };
    }

    /** L'image (à partir de 0) où le coup touche, pour le dieu affiché : animations.properties, sinon Poséidon. */
    private int imageImpact(EntreeJeu bouton) {
        return dieuCourant().imagesImpact.get(bouton);
    }

    // À garder en phase avec les valeurs par défaut de AnimationsCombattant (celles de Poséidon)
    private static int impactParDefaut(EntreeJeu bouton) {
        return switch (bouton) {
            case POING_LEGER -> 8;
            case POING_MOYEN -> 7;
            case POING_FORT -> 6;
            case PIED_LEGER, PIED_MOYEN -> 6;
            case PIED_FORT -> 5;
            default -> throw new IllegalArgumentException("pas un coup normal : " + bouton);
        };
    }

    private TextureRegion imageCourante() {
        Dieu dieu = dieuCourant();
        String fichier = fichierDeLaPlanche(coupCourant().bouton());
        TextureRegion[] images = dieu.imagesParPlanche.computeIfAbsent(fichier, nom -> chargerLaPlanche(dieu, nom));
        return images[indexImage];
    }

    private TextureRegion[] chargerLaPlanche(Dieu dieu, String fichier) {
        Texture texture = new Texture(Gdx.files.internal("combattants/" + dieu.dossier + "/" + fichier + ".png"));
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        textures.add(texture);
        int taille = AnimationsCombattant.TAILLE_IMAGE;
        TextureRegion[] images = new TextureRegion[IMAGES_PAR_PLANCHE];
        for (int i = 0; i < images.length; i++) {
            // même découpage que AnimationsCombattant : ligne par ligne, 3 images par ligne
            images[i] = new TextureRegion(texture, (i % IMAGES_PAR_LIGNE) * taille, (i / IMAGES_PAR_LIGNE) * taille, taille, taille);
        }
        return images;
    }

    // --- dessin ---

    /** Place l'image au milieu de la fenêtre, aussi grande que possible (par quart de pas). */
    private void calculerLaPlace() {
        float largeur = Gdx.graphics.getWidth();
        float hauteur = Gdx.graphics.getHeight();
        float possible = Math.min((largeur - 40f) / AnimationsCombattant.TAILLE_IMAGE,
                (hauteur - 110f) / AnimationsCombattant.TAILLE_IMAGE);
        zoom = Math.max(0.5f, (float) Math.floor(possible * 4f) / 4f);
        imageX = (largeur - AnimationsCombattant.TAILLE_IMAGE * zoom) / 2f;
        imageY = 60f;
    }

    private void dessiner() {
        float largeur = Gdx.graphics.getWidth();
        float hauteur = Gdx.graphics.getHeight();
        float taille = AnimationsCombattant.TAILLE_IMAGE * zoom;

        Gdx.gl.glViewport(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
        Gdx.gl.glClearColor(FOND.r, FOND.g, FOND.b, FOND.a);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        camera.setToOrtho(false, largeur, hauteur);
        camera.update();
        formes.setProjectionMatrix(camera.combined);
        lot.setProjectionMatrix(camera.combined);

        // 1. un fond uni derrière l'image, pour bien voir les zones transparentes
        formes.begin(ShapeRenderer.ShapeType.Filled);
        formes.setColor(FOND_IMAGE);
        formes.rect(imageX, imageY, taille, taille);
        formes.end();

        // 2. l'image du coup, en grand
        lot.begin();
        lot.draw(imageCourante(), imageX, imageY, taille, taille);
        lot.end();

        // 3. la hitbox : remplie en transparence, puis son contour
        Boite boite = boiteCourante();
        RectanglePixels rectangle = CONVERSION.versPixels(boite);
        float boiteX = imageX + rectangle.gauche() * zoom;
        float boiteHaut = imageY + taille - rectangle.haut() * zoom;
        float boiteLargeur = rectangle.largeur() * zoom;
        float boiteHauteur = rectangle.hauteur() * zoom;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        formes.begin(ShapeRenderer.ShapeType.Filled);
        formes.setColor(REMPLISSAGE);
        formes.rect(boiteX, boiteHaut - boiteHauteur, boiteLargeur, boiteHauteur);
        formes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        Gdx.gl.glLineWidth(2f);
        formes.begin(ShapeRenderer.ShapeType.Line);
        formes.setColor(Color.WHITE);                              // le cadre de l'image
        formes.rect(imageX, imageY, taille, taille);
        formes.setColor(LIGNE_REPERE);                             // les repères : milieu du corps et pieds
        float repereX = imageX + AnimationsCombattant.ANCRE_X * zoom;
        float repereY = imageY + AnimationsCombattant.ANCRE_Y * zoom;
        formes.line(repereX, imageY, repereX, imageY + taille);
        formes.line(imageX, repereY, imageX + taille, repereY);
        formes.setColor(modifiees.containsKey(coupCourant().cle()) || geste != Geste.AUCUN ? Color.YELLOW : Color.RED);
        formes.rect(boiteX, boiteHaut - boiteHauteur, boiteLargeur, boiteHauteur);
        formes.end();
        Gdx.gl.glLineWidth(1f);

        // 4. les textes
        dessinerLesTextes(boite, hauteur);
    }

    private void dessinerLesTextes(Boite boite, float hauteur) {
        CoupEditable coup = coupCourant();
        boolean modifie = modifiees.containsKey(coup.cle());
        String impact = indexImage == imageImpact(coup.bouton()) ? "  (image d'impact)" : "";

        lot.begin();
        police.setColor(Color.WHITE);
        police.draw(lot, "Dieu : " + dieuCourant().dossier + "   Coup : " + coup.cle() + "   (" + (indexCoup + 1) + "/" + coups.size() + ")"
                + "     Image " + (indexImage + 1) + "/" + IMAGES_PAR_PLANCHE + impact, 20, hauteur - 15);
        police.setColor(modifie ? Color.YELLOW : Color.WHITE);
        police.draw(lot, String.format(Locale.ROOT, "Hitbox : x = %.1f   y = %.1f   largeur = %.1f   hauteur = %.1f%s",
                boite.x(), boite.y(), boite.largeur(), boite.hauteur(),
                modifie ? "   [modifiée, pas enregistrée]" : ""), 20, hauteur - 38);
        police.setColor(Color.CYAN);
        police.draw(lot, message, 20, hauteur - 61);
        police.setColor(Color.LIGHT_GRAY);
        police.draw(lot, "Souris : glisser dans le vide = tracer la hitbox, glisser dans la boite = la deplacer", 20, 40);
        police.draw(lot, "Tab : dieu     Haut/Bas : coup     Gauche/Droite : image     Suppr : annuler     Ctrl+S : enregistrer     Echap : retour",
                20, 20);
        police.setColor(Color.WHITE);
        lot.end();
    }

    @Override
    public void dispose() {
        formes.dispose();
        lot.dispose();
        police.dispose();
        textures.forEach(Texture::dispose);
    }
}
