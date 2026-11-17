// FabriqueCombattant.java — issue #27
// Package : combat.combattant
// Rôle : construit un combattant à partir du texte de ses fichiers (fiche, coups)
package combat.combattant;

import combat.collision.Boite;
import combat.coup.Coup;
import combat.coup.CoupsDUnBouton;
import combat.coup.CoupsNormaux;
import combat.coup.FrameData;
import combat.coup.Hauteur;
import combat.inputs.EntreeJeu;
import java.io.IOException;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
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

    /** Nom du fichier des statistiques, repris dans les messages d'erreur. */
    private static final String FICHE = "fiche.properties";
    /** Nom du fichier des coups, repris dans les messages d'erreur. */
    private static final String COUPS = "coups.properties";
    /** Nombre de valeurs sur la ligne d'un coup. */
    private static final int VALEURS_PAR_COUP = 13;

    private FabriqueCombattant() {
        // Que des méthodes static : on ne crée jamais d'objet FabriqueCombattant.
    }

    /**
     * Crée un combattant prêt à jouer à partir du texte de ses deux fichiers.
     *
     * @param fiche le contenu de {@code fiche.properties}
     * @param coups le contenu de {@code coups.properties}
     * @param xDepart la position de départ du combattant, en unités du monde
     * @param source d'où viennent ses touches (clavier, manette ou IA)
     * @return le combattant, avec ses statistiques et ses 18 coups
     * @throws IllegalArgumentException si l'un des deux fichiers est mal écrit (le message
     *         dit lequel et où)
     */
    public static Combattant creer(String fiche, String coups, float xDepart, SourceEntrees source) {
        return new Combattant(lireStatistiques(fiche), xDepart, source, lireCoups(coups));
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
                lireTexte(FICHE, fiche, "nom"),
                enEntier(FICHE, "vie", lireTexte(FICHE, fiche, "vie")),
                enDecimal(FICHE, "vitesse_avant", lireTexte(FICHE, fiche, "vitesse_avant")),
                enDecimal(FICHE, "vitesse_arriere", lireTexte(FICHE, fiche, "vitesse_arriere")));
    }

    /**
     * Lit le contenu de {@code coups.properties} : les 18 coups normaux (6 boutons × debout,
     * accroupi, sauté). La clé d'un coup est {@code <bouton>.<position>}, par exemple
     * {@code poing_leger.debout}, et sa valeur contient 13 valeurs séparées par des virgules.
     *
     * @param texte le contenu du fichier
     * @return les coups normaux du dieu
     * @throws IllegalArgumentException si un coup manque, n'a pas 13 valeurs, contient un
     *         nombre illisible ou une hauteur inconnue (le message dit lequel)
     */
    public static CoupsNormaux lireCoups(String texte) {
        Properties coups = charger(texte);
        Map<EntreeJeu, CoupsDUnBouton> parBouton = new EnumMap<>(EntreeJeu.class);
        for (EntreeJeu bouton : CoupsNormaux.BOUTONS) {
            // POING_LEGER → "poing_leger" (Locale.ROOT : même résultat sur toutes les machines)
            String nom = bouton.name().toLowerCase(Locale.ROOT);
            parBouton.put(bouton, new CoupsDUnBouton(
                    lireCoup(coups, nom + ".debout"),
                    lireCoup(coups, nom + ".accroupi"),
                    lireCoup(coups, nom + ".saute")));
        }
        return new CoupsNormaux(parBouton);
    }

    /**
     * Lit la ligne d'un coup. Ordre des 13 valeurs : démarrage, actif, récupération, dégâts,
     * hitstun, blockstun, hitstop, recul, hauteur, puis la hitbox (x, y, largeur, hauteur).
     */
    private static Coup lireCoup(Properties coups, String cle) {
        String[] valeurs = lireTexte(COUPS, coups, cle).split(",");
        if (valeurs.length != VALEURS_PAR_COUP) {
            throw new IllegalArgumentException(COUPS + " : " + cle + " a " + valeurs.length
                    + " valeurs au lieu de " + VALEURS_PAR_COUP);
        }
        FrameData frameData = new FrameData(
                entierDuCoup(cle, valeurs, 0),     // démarrage
                entierDuCoup(cle, valeurs, 1),     // actif
                entierDuCoup(cle, valeurs, 2),     // récupération
                entierDuCoup(cle, valeurs, 4),     // hitstun
                entierDuCoup(cle, valeurs, 5),     // blockstun
                entierDuCoup(cle, valeurs, 6));    // hitstop
        Boite hitbox = new Boite(
                decimalDuCoup(cle, valeurs, 9),    // x : devant le corps
                decimalDuCoup(cle, valeurs, 10),   // y : au-dessus des pieds
                decimalDuCoup(cle, valeurs, 11),   // largeur
                decimalDuCoup(cle, valeurs, 12));  // hauteur
        return new Coup(frameData,
                entierDuCoup(cle, valeurs, 3),     // dégâts
                entierDuCoup(cle, valeurs, 7),     // recul
                hauteurDuCoup(cle, valeurs[8].trim()),
                hitbox);
    }

    /** Convertit la n-ième valeur d'un coup en entier (n compté à partir de 0). */
    private static int entierDuCoup(String cle, String[] valeurs, int n) {
        return enEntier(COUPS, cle + " (valeur n° " + (n + 1) + ")", valeurs[n].trim());
    }

    /** Convertit la n-ième valeur d'un coup en nombre à virgule (n compté à partir de 0). */
    private static float decimalDuCoup(String cle, String[] valeurs, int n) {
        return enDecimal(COUPS, cle + " (valeur n° " + (n + 1) + ")", valeurs[n].trim());
    }

    /** Convertit HAUT, MILIEU ou BAS en {@link Hauteur} ; erreur si le mot est inconnu. */
    private static Hauteur hauteurDuCoup(String cle, String valeur) {
        try {
            return Hauteur.valueOf(valeur);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    COUPS + " : " + cle + ", hauteur inconnue : " + valeur, e);
        }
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

    /** Rend la valeur de la clé, sans espaces autour ; erreur (qui nomme le fichier) si la clé manque. */
    private static String lireTexte(String fichier, Properties proprietes, String cle) {
        String valeur = proprietes.getProperty(cle);
        if (valeur == null) {
            throw new IllegalArgumentException(fichier + " : il manque la clé " + cle);
        }
        return valeur.trim();
    }

    /** Convertit le texte en entier ; erreur qui dit quel fichier et quelle valeur sinon. */
    private static int enEntier(String fichier, String quoi, String valeur) {
        try {
            return Integer.parseInt(valeur);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    fichier + " : " + quoi + " n'est pas un entier : " + valeur, e);
        }
    }

    /** Convertit le texte en nombre à virgule ; erreur qui dit quel fichier et quelle valeur sinon. */
    private static float enDecimal(String fichier, String quoi, String valeur) {
        try {
            return Float.parseFloat(valeur);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    fichier + " : " + quoi + " n'est pas un nombre : " + valeur, e);
        }
    }
}
