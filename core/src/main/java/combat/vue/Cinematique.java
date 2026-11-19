// Cinematique.java — issue #34
// Package : combat.vue
// Rôle : la cinématique du coup spécial d'un dieu (suite d'images JPG + un son), jouée en plein écran
package combat.vue;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Disposable;

/**
 * La cinématique du coup spécial d'un dieu : les images {@code 000.jpg}, {@code 001.jpg}…
 * et un {@code son.wav} facultatif, dans {@code assets/cinematiques/<dieu>/}. Sans ce dossier,
 * on prend {@code assets/cinematiques/special/}.
 *
 * <p>Une seule texture est gardée en mémoire : chaque image est lue sur le disque au moment
 * où elle s'affiche, puis dessinée dans cette texture.</p>
 */
final class Cinematique implements Disposable {

    private static final String DOSSIER_PAR_DEFAUT = "cinematiques/special/";
    private static final float VOLUME_SON = 0.8f;

    private final String dossier;
    private final int nombreImages;
    private final Texture ecran;
    private final Sound son;
    private int imageAffichee;

    private Cinematique(String dossier) {
        this.dossier = dossier;
        int nombre = 0;
        while (fichierImage(nombre).exists()) {
            nombre++;
        }
        nombreImages = nombre;
        if (nombre > 0) {
            Pixmap premiere = new Pixmap(fichierImage(0));
            ecran = new Texture(premiere);
            premiere.dispose();
            ecran.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        } else {
            ecran = null;
        }
        FileHandle fichierSon = Gdx.files.internal(dossier + "son.wav");
        son = fichierSon.exists() ? Gdx.audio.newSound(fichierSon) : null;
    }

    /**
     * Charge la cinématique d'un dieu, ou celle par défaut s'il n'a pas la sienne.
     *
     * @param dossierDieu le dossier du dieu, par exemple {@code zeus}
     * @return la cinématique (éventuellement sans image, si aucun dossier n'existe)
     */
    static Cinematique pour(String dossierDieu) {
        String propre = "cinematiques/" + dossierDieu + "/";
        boolean aLaSienne = Gdx.files.internal(propre + "000.jpg").exists();
        return new Cinematique(aLaSienne ? propre : DOSSIER_PAR_DEFAUT);
    }

    private FileHandle fichierImage(int numero) {
        return Gdx.files.internal(dossier + String.format("%03d.jpg", numero));
    }

    /** @return le nombre d'images (0 : pas de cinématique) */
    int nombreImages() {
        return nombreImages;
    }

    /**
     * L'image à afficher, lue sur le disque seulement si elle change.
     *
     * @param numero le numéro de l'image, à partir de 0
     * @return la texture qui contient cette image
     */
    Texture image(int numero) {
        int n = Math.max(0, Math.min(nombreImages - 1, numero));
        if (n != imageAffichee) {
            Pixmap pixmap = new Pixmap(fichierImage(n));
            ecran.draw(pixmap, 0, 0);
            pixmap.dispose();
            imageAffichee = n;
        }
        return ecran;
    }

    /** Lance le son depuis le début. */
    void jouerSon() {
        if (son != null) {
            son.play(VOLUME_SON);
        }
    }

    /** Coupe le son (nouveau match). */
    void arreterSon() {
        if (son != null) {
            son.stop();
        }
    }

    @Override
    public void dispose() {
        if (ecran != null) {
            ecran.dispose();
        }
        if (son != null) {
            son.dispose();
        }
    }
}
