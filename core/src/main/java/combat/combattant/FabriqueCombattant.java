// FabriqueCombattant.java — issue #27
// Package : combat.combattant
// Rôle : construit un combattant à partir du texte de ses fichiers (fiche, coups)
package combat.combattant;

import java.io.IOException;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.util.Properties;

/**
 * Fabrique de combattants (patron Fabrique) : transforme le texte des fichiers d'un dieu
 * en objets du jeu. Le format est décrit dans {@code docs/format-combattant.md}.
 *
 * <p>La Fabrique reçoit du texte, pas un chemin de fichier : c'est la vue qui lit les
 * fichiers avec LibGDX. Le modèle reste ainsi indépendant de LibGDX et se teste sans
 * fenêtre.</p>
 */
public final class FabriqueCombattant {

    private FabriqueCombattant() {
        // Que des méthodes static : on ne crée jamais d'objet FabriqueCombattant.
    }

    /**
     * Lit le contenu de {@code fiche.properties} : nom, vie et vitesses.
     *
     * @param texte le contenu du fichier
     * @return les statistiques du dieu
     * @throws IllegalArgumentException si une clé manque, si un nombre est illisible ou
     *         si une valeur est absurde (le message dit laquelle)
     */
    public static Statistiques lireStatistiques(String texte) {
        Properties fiche = charger(texte);
        return new Statistiques(
                lireTexte(fiche, "nom"),
                lireEntier(fiche, "vie"),
                lireDecimal(fiche, "vitesse_avant"),
                lireDecimal(fiche, "vitesse_arriere"));
    }

    /** Charge le texte dans un Properties (clé = valeur). */
    private static Properties charger(String texte) {
        Properties proprietes = new Properties();
        try {
            proprietes.load(new StringReader(texte));
        } catch (IOException e) {
            // Ne peut pas arriver avec un StringReader, mais Java oblige à le traiter
            throw new UncheckedIOException(e);
        }
        return proprietes;
    }

    /** Rend la valeur de la clé, sans espaces autour ; erreur si la clé manque. */
    private static String lireTexte(Properties proprietes, String cle) {
        String valeur = proprietes.getProperty(cle);
        if (valeur == null) {
            throw new IllegalArgumentException("fiche.properties : il manque la clé " + cle);
        }
        return valeur.trim();
    }

    /** Rend la valeur de la clé convertie en entier ; erreur si ce n'est pas un entier. */
    private static int lireEntier(Properties proprietes, String cle) {
        String valeur = lireTexte(proprietes, cle);
        try {
            return Integer.parseInt(valeur);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "fiche.properties : " + cle + " n'est pas un entier : " + valeur, e);
        }
    }

    /** Rend la valeur de la clé convertie en nombre à virgule ; erreur si ce n'en est pas un. */
    private static float lireDecimal(Properties proprietes, String cle) {
        String valeur = lireTexte(proprietes, cle);
        try {
            return Float.parseFloat(valeur);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "fiche.properties : " + cle + " n'est pas un nombre : " + valeur, e);
        }
    }
}
