// ImagesCles.java — issue #34
// Package : combat.vue
// Rôle : les numéros d'images propres à un dieu (impact des coups, début des touchés), lus dans animations.properties
package combat.vue;

import java.io.IOException;
import java.io.StringReader;
import java.util.Properties;

/**
 * Les images clés d'un dieu, lues dans {@code assets/combattants/<dieu>/animations.properties}.
 *
 * <p>Chaque planche n'est pas dessinée pareil d'un dieu à l'autre : l'image où le coup
 * touche, ou celle où le choc est reçu, change de place. Le fichier donne ces numéros,
 * en comptant à partir de 1 (1 = la première image de la planche). Une clé absente
 * garde la valeur prévue par {@link AnimationsCombattant} (celle de Poséidon).
 *
 * <p>Exemple : {@code impact.poing_leger = 5} veut dire que le poing léger touche
 * sur la 5ᵉ image de {@code poing.png}.
 */
final class ImagesCles {

    /** Une planche contient au plus 3 × 3 images. */
    static final int NOMBRE_MAX = 9;

    private final Properties valeurs;

    private ImagesCles(Properties valeurs) {
        this.valeurs = valeurs;
    }

    /** Aucune clé : toutes les valeurs par défaut. */
    static ImagesCles parDefaut() {
        return new ImagesCles(new Properties());
    }

    /**
     * Lit le texte d'un fichier {@code animations.properties}.
     *
     * @param texte le contenu du fichier
     * @return les images clés lues
     */
    static ImagesCles lire(String texte) {
        Properties valeurs = new Properties();
        try {
            valeurs.load(new StringReader(texte));
        } catch (IOException e) {
            throw new IllegalArgumentException("animations.properties illisible", e);
        }
        return new ImagesCles(valeurs);
    }

    /**
     * Le numéro d'image d'une clé, à partir de 0 comme dans le code.
     *
     * @param cle la clé, par exemple {@code impact.poing_leger}
     * @param parDefaut la valeur (à partir de 0) si la clé est absente
     * @return l'indice de l'image dans la planche, à partir de 0
     */
    int indice(String cle, int parDefaut) {
        String texte = valeurs.getProperty(cle);
        if (texte == null) {
            return parDefaut;
        }
        int numero;
        try {
            numero = Integer.parseInt(texte.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("animations.properties : " + cle + " n'est pas un entier : " + texte.trim());
        }
        if (numero < 1 || numero > NOMBRE_MAX) {
            throw new IllegalArgumentException("animations.properties : " + cle + " doit être entre 1 et " + NOMBRE_MAX + " : " + numero);
        }
        return numero - 1;
    }
}
