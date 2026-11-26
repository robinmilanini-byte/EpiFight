// StatistiquesTest.java — issue #27
// Package : combat.combattant
// Rôle : tests des statistiques d'un dieu : valeurs gardées, valeurs absurdes refusées
package combat.combattant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class StatistiquesTest {

    @Test
    void desStatistiquesValidesGardentLeursValeurs() {
        Statistiques poseidon = new Statistiques("Poséidon", 1000, 4f, 3f);

        assertEquals("Poséidon", poseidon.nom());
        assertEquals(1000, poseidon.vieMax());
        assertEquals(4f, poseidon.vitesseAvant());
        assertEquals(3f, poseidon.vitesseArriere());
    }

    @Test
    void unNomVideOuNulEstRefuse() {
        // Le nom peut être un surnom, mais pas rien
        assertThrows(IllegalArgumentException.class, () -> new Statistiques(null, 1000, 4f, 3f));
        assertThrows(IllegalArgumentException.class, () -> new Statistiques("   ", 1000, 4f, 3f));
    }

    @Test
    void uneVieAZeroEstRefusee() {
        assertThrows(IllegalArgumentException.class, () -> new Statistiques("Poséidon", 0, 4f, 3f));
    }

    @Test
    void uneVitesseNegativeEstRefusee() {
        assertThrows(IllegalArgumentException.class, () -> new Statistiques("Poséidon", 1000, -4f, 3f));
        assertThrows(IllegalArgumentException.class, () -> new Statistiques("Poséidon", 1000, 4f, -3f));
    }
}

