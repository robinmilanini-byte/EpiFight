// BoiteTest.java — issue #15
// Package : combat.collision
// Rôle : tests du rectangle AABB : chevauchement, bord contre bord
package combat.collision;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BoiteTest {

    // A : un corps debout, coin en bas à gauche en (0, 0), 80 de large, 200 de haut
    private final Boite a = new Boite(0, 0, 80, 200);

    // --- Test 1 : recouvrement ---
    @Test
    void deuxBoitesQuiSeChevauchent() {
        // 1. Préparer : B recouvre le coin haut-droit de A
        Boite b = new Boite(60, 150, 80, 200);

        // 3. Vérifier : elles se chevauchent
        assertTrue(a.chevauche(b));
    }

    // --- Test 2 : bord contre bord ---
    @Test
    void bordContreBordEllesNeSeChevauchentPas() {
        // 1. Préparer : une boîte qui commence pile où A finit (à droite)
        Boite aDroite = new Boite(80, 0, 80, 200);
        // 1. Préparer : une boîte qui commence pile où A finit (au-dessus)
        Boite auDessus = new Boite(0, 200, 80, 200);

        // 3. Vérifier : bord contre bord, pas de touche
        assertFalse(a.chevauche(aDroite));
        assertFalse(a.chevauche(auDessus));
    }

    // --- Test 3 : éloignées ---
    @Test
    void deuxBoitesEloigneesNeSeChevauchentPas() {
        // 3. Vérifier : loin à droite, pas de touche
        assertFalse(a.chevauche(new Boite(500, 0, 80, 200)));
        // 3. Vérifier : loin au-dessus, pas de touche
        assertFalse(a.chevauche(new Boite(0, 500, 80, 200)));
    }

    // --- Test 4 : l'une dans l'autre ---
    @Test
    void unePetiteBoiteALInterieurChevauche() {
        // 3. Vérifier : une petite boîte entièrement à l'intérieur de A la chevauche
        assertTrue(a.chevauche(new Boite(10, 10, 20, 20)));
    }

    // --- Test 5 : symétrie ---
    @Test
    void lOrdreNeComptePas() {
        // 1. Préparer : la même boîte B qu'au test 1
        Boite b = new Boite(60, 150, 80, 200);

        // 3. Vérifier : l'ordre ne compte pas, si A chevauche B alors B chevauche A
        assertEquals(a.chevauche(b), b.chevauche(a));
    }
}

