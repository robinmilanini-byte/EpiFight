// FichierCoupsTest.java — issue #32
// Package : combat.coup
// Rôle : tests de la lecture et de la réécriture de la hitbox dans coups.properties
package combat.coup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import combat.collision.Boite;
import combat.combattant.FabriqueCombattant;
import combat.inputs.EntreeJeu;
import org.junit.jupiter.api.Test;

class FichierCoupsTest {

    /** Les 18 coups, avec des commentaires, comme dans le vrai fichier. */
    private static final String COUPS = ligne("poing_leger", "debout", "4, 3, 8, 40, 14, 10, 6, 15, MILIEU, 30, 140, 50, 20")
            .replace("poing_leger.debout", "# Poséidon : les 18 coups\n# dém act réc dégâts hitstun blockstun hitstop recul hauteur x y larg haut\npoing_leger.debout")
            + ligne("poing_leger", "accroupi", "5, 3, 9, 35, 13, 9, 6, 15, BAS, 30, 80, 50, 20")
            + ligne("poing_leger", "saute", "5, 6, 0, 50, 15, 11, 7, 15, HAUT, 20, 70, 50, 25")
            + autresBoutons();

    private static String ligne(String bouton, String position, String valeurs) {
        return String.format("%-20s = %s%n", bouton + "." + position, valeurs).replace("\r", "");
    }

    private static String autresBoutons() {
        StringBuilder texte = new StringBuilder();
        for (String bouton : new String[] {"poing_moyen", "poing_fort", "pied_leger", "pied_moyen", "pied_fort"}) {
            for (String position : new String[] {"debout", "accroupi", "saute"}) {
                texte.append(ligne(bouton, position, "6, 3, 12, 60, 16, 12, 7, 25, MILIEU, 30, 140, 60, 20"));
            }
        }
        return texte.toString();
    }

    // --- lecture ---

    @Test
    void laHitboxEstLueDansLesValeursDixATreize() {
        Boite hitbox = FichierCoups.lireHitbox(COUPS, "poing_leger.accroupi");

        assertEquals(new Boite(30, 80, 50, 20), hitbox);
    }

    @Test
    void uneCleInconnueEstSignalee() {
        IllegalArgumentException erreur = assertThrows(IllegalArgumentException.class,
                () -> FichierCoups.lireHitbox(COUPS, "poing_leger.vole"));

        assertTrue(erreur.getMessage().contains("poing_leger.vole"), erreur.getMessage());
    }

    @Test
    void uneLigneCommenteeNEstPasUnCoup() {
        String texte = "# poing_leger.debout = 4, 3, 8, 40, 14, 10, 6, 15, MILIEU, 1, 2, 3, 4\n" + COUPS;

        assertEquals(new Boite(30, 140, 50, 20), FichierCoups.lireHitbox(texte, "poing_leger.debout"));
    }

    @Test
    void uneLigneAvecTropPeuDeValeursEstSignalee() {
        String texte = COUPS.replace("MILIEU, 30, 140, 50, 20", "MILIEU, 30, 140, 50");

        IllegalArgumentException erreur = assertThrows(IllegalArgumentException.class,
                () -> FichierCoups.lireHitbox(texte, "poing_leger.debout"));

        assertTrue(erreur.getMessage().contains("12 valeurs"), erreur.getMessage());
    }

    @Test
    void unNombreIllisibleEstSignale() {
        String texte = COUPS.replace("MILIEU, 30, 140, 50, 20", "MILIEU, 30, haut, 50, 20");

        IllegalArgumentException erreur = assertThrows(IllegalArgumentException.class,
                () -> FichierCoups.lireHitbox(texte, "poing_leger.debout"));

        assertTrue(erreur.getMessage().contains("valeur n° 11"), erreur.getMessage());
    }

    // --- écriture ---

    @Test
    void seuleLaHitboxDeLaLigneChange() {
        String nouveau = FichierCoups.remplacerHitbox(COUPS, "poing_leger.accroupi", new Boite(45, 90, 60, 25));

        // La ligne visée : les 9 premières valeurs sont intactes, la hitbox a changé
        assertEquals(new Boite(45, 90, 60, 25), FichierCoups.lireHitbox(nouveau, "poing_leger.accroupi"));
        assertTrue(nouveau.contains("5, 3, 9, 35, 13, 9, 6, 15, BAS, 45, 90, 60, 25"), nouveau);
        // Tout le reste du fichier est identique, commentaires compris
        assertEquals(COUPS.replace("BAS, 30, 80, 50, 20", "BAS, 45, 90, 60, 25"), nouveau);
    }

    @Test
    void lesAutresCoupsNeBougentPas() {
        String nouveau = FichierCoups.remplacerHitbox(COUPS, "pied_fort.saute", new Boite(1, 2, 3, 4));

        assertEquals(new Boite(30, 80, 50, 20), FichierCoups.lireHitbox(nouveau, "poing_leger.accroupi"));
        assertEquals(new Boite(30, 140, 60, 20), FichierCoups.lireHitbox(nouveau, "pied_fort.debout"));
    }

    @Test
    void lesNombresSontEcritsAuDixiemeAvecUnPoint() {
        String nouveau = FichierCoups.remplacerHitbox(COUPS, "poing_leger.debout", new Boite(33.46f, -2.54f, 50.04f, 20.0f));

        assertTrue(nouveau.contains("MILIEU, 33.5, -2.5, 50, 20"), nouveau);
        assertFalse(nouveau.contains("33,5"), "la virgule est interdite dans les nombres");
    }

    @Test
    void uneHitboxSansLargeurOuHauteurEstRefusee() {
        // Le fichier ne doit plus jamais être relisible par la Fabrique, donc largeur
        // et hauteur strictement positives, y compris les valeurs arrondies à 0
        // (Boite(x, y, largeur, hauteur))
        assertThrows(IllegalArgumentException.class,
                () -> FichierCoups.remplacerHitbox(COUPS, "poing_leger.debout", new Boite(30, 140, 0, 20)));
        assertThrows(IllegalArgumentException.class,
                () -> FichierCoups.remplacerHitbox(COUPS, "poing_leger.debout", new Boite(30, 140, 0.004f, 20)));
        assertThrows(IllegalArgumentException.class,
                () -> FichierCoups.remplacerHitbox(COUPS, "poing_leger.debout", new Boite(30, 140, -1, 20)));
        assertThrows(IllegalArgumentException.class,
                () -> FichierCoups.remplacerHitbox(COUPS, "poing_leger.debout", new Boite(30, 140, 50, 0)));
    }

    @Test
    void lesLignesVidesOuCommenteesSontIgnorees() {
        // Une ligne vide et un commentaire Properties avec « ! » au milieu du fichier
        String texte = "\n! un commentaire d'alerte\npoing_leger.debout   = 4, 3, 8, 40, 14, 10, 6, 15, MILIEU, 1, 2, 3, 4\n";

        assertEquals(new Boite(1, 2, 3, 4), FichierCoups.lireHitbox(texte, "poing_leger.debout"));
    }

    @Test
    void uneLigneSansCleNEstPasUnCoup() {
        String texte = "= une valeur sans clé\n\n" + COUPS;

        assertEquals(new Boite(30, 140, 50, 20), FichierCoups.lireHitbox(texte, "poing_leger.debout"));
    }

    @Test
    void laDerniereLigneSansFinDeLigneEstGardee() {
        String sansFin = COUPS.stripTrailing();

        String nouveau = FichierCoups.remplacerHitbox(sansFin, "pied_fort.saute", new Boite(1, 2, 3, 4));

        assertFalse(nouveau.endsWith("\n"), nouveau);
        assertEquals(new Boite(1, 2, 3, 4), FichierCoups.lireHitbox(nouveau + "\n", "pied_fort.saute"));
    }

    @Test
    void lesFinsDeLigneWindowsSontGardees() {
        String windows = COUPS.replace("\n", "\r\n");

        String nouveau = FichierCoups.remplacerHitbox(windows, "poing_leger.debout", new Boite(31, 141, 51, 21));

        assertEquals(windows.replace("MILIEU, 30, 140, 50, 20", "MILIEU, 31, 141, 51, 21"), nouveau);
    }

    @Test
    void siLaCleEstEcriteDeuxFoisLaDerniereEstModifiee() {
        // Comme Properties : la dernière ligne gagne, c'est donc celle que la Fabrique lit
        String texte = ligne("poing_leger", "debout", "4, 3, 8, 40, 14, 10, 6, 15, MILIEU, 1, 2, 3, 4") + COUPS;

        String nouveau = FichierCoups.remplacerHitbox(texte, "poing_leger.debout", new Boite(7, 8, 9, 10));

        assertTrue(nouveau.startsWith(ligne("poing_leger", "debout", "4, 3, 8, 40, 14, 10, 6, 15, MILIEU, 1, 2, 3, 4")));
        assertEquals(new Boite(7, 8, 9, 10), FichierCoups.lireHitbox(nouveau, "poing_leger.debout"));
    }

    @Test
    void uneBoiteSansLargeurOuSansHauteurEstRefusee() {
        // La Fabrique refuserait le fichier : on empêche de l'écrire
        assertThrows(IllegalArgumentException.class,
                () -> FichierCoups.remplacerHitbox(COUPS, "poing_leger.debout", new Boite(30, 140, 0, 20)));
        assertThrows(IllegalArgumentException.class,
                () -> FichierCoups.remplacerHitbox(COUPS, "poing_leger.debout", new Boite(30, 140, 50, -3)));
    }

    @Test
    void uneCleInconnueNeModifieRien() {
        assertThrows(IllegalArgumentException.class,
                () -> FichierCoups.remplacerHitbox(COUPS, "poing_leger.vole", new Boite(1, 1, 1, 1)));
    }

    // --- le fichier réécrit reste lisible par le jeu ---

    @Test
    void laFabriqueLitLeFichierReecrit() {
        String nouveau = FichierCoups.remplacerHitbox(COUPS, "poing_leger.accroupi", new Boite(45, 90, 60, 25));

        CoupsNormaux coups = FabriqueCombattant.lireCoups(nouveau);

        Boite hitbox = coups.pour(EntreeJeu.POING_LEGER).accroupi().hitbox();
        assertEquals(new Boite(45, 90, 60, 25), hitbox);
        // Et un coup voisin n'a pas bougé
        assertEquals(new Boite(30, 140, 50, 20), coups.pour(EntreeJeu.POING_LEGER).debout().hitbox());
    }
}
