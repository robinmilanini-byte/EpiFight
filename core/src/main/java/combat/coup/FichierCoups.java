// FichierCoups.java — issue #32
// Package : combat.coup
// Rôle : lire et réécrire la hitbox d'un coup (valeurs 10 à 13) dans le texte de coups.properties
package combat.coup;

import combat.collision.Boite;
import java.util.Locale;

/**
 * Modifie la hitbox d'un coup directement dans le texte de {@code coups.properties}, sans
 * toucher au reste du fichier : les commentaires, les autres lignes, les 9 premières valeurs
 * de la ligne, les espaces et les fins de ligne restent tels quels.
 *
 * <p>Le format est celui de {@code docs/format-combattant.md} : une ligne
 * {@code <bouton>.<position> = <13 valeurs>}, la hitbox étant les valeurs n° 10 à 13
 * (x, y, largeur, hauteur). Indépendant de LibGDX : il travaille sur du texte, comme la
 * {@code FabriqueCombattant}.</p>
 */
public final class FichierCoups {

    /** Nombre de valeurs sur la ligne d'un coup. */
    private static final int VALEURS_PAR_COUP = 13;

    /** Place (à partir de 0) de la première valeur de la hitbox : la valeur n° 10. */
    private static final int PREMIERE_VALEUR_HITBOX = 9;

    private static final String FICHIER = "coups.properties";

    private FichierCoups() {
    }

    /**
     * Lit la hitbox d'un coup.
     *
     * @param texte le contenu de {@code coups.properties}
     * @param cle la clé du coup, par exemple {@code poing_leger.debout}
     * @return la hitbox (valeurs 10 à 13 de la ligne)
     * @throws IllegalArgumentException si la clé manque, si la ligne n'a pas 13 valeurs ou si
     *         un nombre est illisible (le message dit lequel)
     */
    public static Boite lireHitbox(String texte, String cle) {
        String[] valeurs = valeursDeLaLigne(texte, cle);
        return new Boite(
                nombre(cle, valeurs, PREMIERE_VALEUR_HITBOX),
                nombre(cle, valeurs, PREMIERE_VALEUR_HITBOX + 1),
                nombre(cle, valeurs, PREMIERE_VALEUR_HITBOX + 2),
                nombre(cle, valeurs, PREMIERE_VALEUR_HITBOX + 3));
    }

    /**
     * Remplace la hitbox d'un coup et renvoie le nouveau texte. Seules les valeurs 10 à 13
     * de cette ligne changent. Les nombres sont arrondis au dixième et écrits avec un point.
     *
     * @param texte le contenu actuel de {@code coups.properties}
     * @param cle la clé du coup, par exemple {@code poing_leger.accroupi}
     * @param hitbox la nouvelle hitbox
     * @return le texte modifié
     * @throws IllegalArgumentException si la clé manque, si la ligne n'a pas 13 valeurs, ou si
     *         la boîte n'a pas une largeur et une hauteur strictement positives (le fichier
     *         ne pourrait plus être lu par la Fabrique)
     */
    public static String remplacerHitbox(String texte, String cle, Boite hitbox) {
        if (formater(hitbox.largeur()).equals("0") || hitbox.largeur() < 0
                || formater(hitbox.hauteur()).equals("0") || hitbox.hauteur() < 0) {
            throw new IllegalArgumentException(
                    FICHIER + " : la hitbox de " + cle + " doit avoir une largeur et une hauteur > 0");
        }
        String[] lignes = texte.split("(?<=\n)", -1);   // on garde les fins de ligne avec leur ligne
        int numero = derniereLigneDeLaCle(lignes, cle);

        String ligne = lignes[numero];
        String fin = finDeLigne(ligne);
        String contenu = ligne.substring(0, ligne.length() - fin.length());
        int egal = contenu.indexOf('=');
        String debut = contenu.substring(0, egal + 1);           // « poing_leger.debout = » ou « ...= »
        String[] valeurs = verifierLeNombre(cle, contenu.substring(egal + 1).split(",", -1));

        float[] nouvelles = {hitbox.x(), hitbox.y(), hitbox.largeur(), hitbox.hauteur()};
        for (int i = 0; i < nouvelles.length; i++) {
            String ancienne = valeurs[PREMIERE_VALEUR_HITBOX + i];
            valeurs[PREMIERE_VALEUR_HITBOX + i] =
                    espacesAvant(ancienne) + formater(nouvelles[i]) + espacesApres(ancienne);
        }
        lignes[numero] = debut + String.join(",", valeurs) + fin;
        return String.join("", lignes);
    }

    /** Écrit un nombre au dixième près, avec un point, sans « .0 » inutile : 30, 33.5, -2.5. */
    static String formater(float valeur) {
        float arrondi = Math.round(valeur * 10) / 10f;
        if (arrondi == 0) {
            return "0";                                   // évite « -0 »
        }
        if (arrondi == Math.floor(arrondi)) {
            return String.valueOf((int) arrondi);
        }
        return String.format(Locale.ROOT, "%.1f", arrondi);
    }

    // --- recherche de la ligne ---

    private static String[] valeursDeLaLigne(String texte, String cle) {
        String[] lignes = texte.split("(?<=\n)", -1);
        String ligne = lignes[derniereLigneDeLaCle(lignes, cle)];
        String contenu = ligne.substring(0, ligne.length() - finDeLigne(ligne).length());
        return verifierLeNombre(cle, contenu.substring(contenu.indexOf('=') + 1).split(",", -1));
    }

    /** Numéro de la dernière ligne qui définit la clé (comme {@code Properties}, la dernière gagne). */
    private static int derniereLigneDeLaCle(String[] lignes, String cle) {
        int trouvee = -1;
        for (int i = 0; i < lignes.length; i++) {
            String debut = lignes[i].stripLeading();
            if (debut.isEmpty() || debut.startsWith("#") || debut.startsWith("!")) {
                continue;                                  // ligne vide ou commentaire
            }
            int egal = debut.indexOf('=');
            if (egal > 0 && debut.substring(0, egal).trim().equals(cle)) {
                trouvee = i;
            }
        }
        if (trouvee < 0) {
            throw new IllegalArgumentException(FICHIER + " : le coup " + cle + " est introuvable");
        }
        return trouvee;
    }

    private static String[] verifierLeNombre(String cle, String[] valeurs) {
        if (valeurs.length != VALEURS_PAR_COUP) {
            throw new IllegalArgumentException(FICHIER + " : " + cle + " a " + valeurs.length
                    + " valeurs au lieu de " + VALEURS_PAR_COUP);
        }
        return valeurs;
    }

    private static float nombre(String cle, String[] valeurs, int n) {
        try {
            return Float.parseFloat(valeurs[n].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(FICHIER + " : " + cle + " (valeur n° " + (n + 1)
                    + ") n'est pas un nombre : " + valeurs[n].trim());
        }
    }

    // --- mise en forme à conserver ---

    private static String finDeLigne(String ligne) {
        if (ligne.endsWith("\r\n")) {
            return "\r\n";
        }
        return ligne.endsWith("\n") ? "\n" : "";
    }

    private static String espacesAvant(String texte) {
        return texte.substring(0, texte.length() - texte.stripLeading().length());
    }

    private static String espacesApres(String texte) {
        return texte.substring(texte.stripTrailing().length());
    }
}
