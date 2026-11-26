// ConversionImage.java — issue #32
// Package : combat.collision
// Rôle : passer d'un rectangle tracé sur une image du sprite à une Boite du combattant, et inversement
package combat.collision;

/**
 * Relie les pixels d'une image de sprite aux coordonnées d'une {@link Boite} du combattant.
 * Indépendant de LibGDX : l'éditeur de boîtes lui donne les chiffres du dessin
 * (ancre, échelle), et les tests peuvent le vérifier sans ouvrir de fenêtre.
 *
 * <p>Dans l'image, l'origine est le coin <b>en haut à gauche</b> et y descend (comme à
 * l'écran). Dans la {@code Boite}, x est la distance <b>devant</b> le milieu du corps et y la
 * hauteur <b>au-dessus des pieds</b> (le combattant regarde à droite).</p>
 *
 * @param ancreX position, dans l'image, du milieu du corps (en pixels depuis la gauche)
 * @param ancreY nombre de pixels entre le bas de l'image et les pieds
 * @param echelle taille d'un pixel de l'image dans le monde du jeu
 * @param tailleImage côté de l'image carrée, en pixels
 */
public record ConversionImage(float ancreX, float ancreY, float echelle, float tailleImage) {

    /**
     * Un rectangle en pixels de l'image : coin en haut à gauche, y vers le bas.
     *
     * @param gauche abscisse du bord gauche, en pixels depuis le bord gauche de l'image
     * @param haut ordonnée du bord haut, en pixels depuis le haut de l'image
     * @param largeur largeur du rectangle, en pixels
     * @param hauteur hauteur du rectangle, en pixels
     */
    public record RectanglePixels(float gauche, float haut, float largeur, float hauteur) {
    }

    /**
     * Vérifie que l'échelle et la taille de l'image sont positives.
     *
     * @throws IllegalArgumentException si l'échelle ou la taille n'est pas strictement positive
     */
    public ConversionImage {
        if (echelle <= 0 || tailleImage <= 0) {
            throw new IllegalArgumentException(
                    "échelle et taille de l'image doivent être > 0 (reçu " + echelle + " et " + tailleImage + ")");
        }
    }

    /**
     * Transforme un rectangle tracé sur l'image en {@code Boite} du combattant.
     * Les deux coins peuvent être donnés dans n'importe quel ordre.
     *
     * @param pixelAX x du premier coin, en pixels de l'image
     * @param pixelAY y du premier coin, en pixels de l'image (vers le bas)
     * @param pixelBX x du coin opposé
     * @param pixelBY y du coin opposé
     * @return la boîte, décrite comme si le combattant regardait à droite
     */
    public Boite versBoite(float pixelAX, float pixelAY, float pixelBX, float pixelBY) {
        float gauche = Math.min(pixelAX, pixelBX);
        float bas = Math.max(pixelAY, pixelBY);          // le bord du bas a le plus grand y d'image
        float largeurPixels = Math.abs(pixelBX - pixelAX);
        float hauteurPixels = Math.abs(pixelBY - pixelAY);

        float distanceDevant = (gauche - ancreX) * echelle;
        float auDessusDesPieds = ((tailleImage - bas) - ancreY) * echelle;   // on repart du bas de l'image
        return new Boite(distanceDevant, auDessusDesPieds,
                largeurPixels * echelle, hauteurPixels * echelle);
    }

    /**
     * Opération inverse : où dessiner une {@code Boite} sur l'image.
     *
     * @param boite une boîte du combattant (regard vers la droite)
     * @return le rectangle correspondant, en pixels de l'image
     */
    public RectanglePixels versPixels(Boite boite) {
        float gauche = boite.x() / echelle + ancreX;
        float basDepuisLeBas = boite.y() / echelle + ancreY;
        float hauteurPixels = boite.hauteur() / echelle;
        float haut = tailleImage - (basDepuisLeBas + hauteurPixels);
        return new RectanglePixels(gauche, haut, boite.largeur() / echelle, hauteurPixels);
    }
}
