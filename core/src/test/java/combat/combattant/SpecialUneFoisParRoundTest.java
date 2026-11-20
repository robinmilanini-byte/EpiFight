// SpecialUneFoisParRoundTest.java — issue #38
// Package : combat.combattant
// Rôle : le spécial ne sert qu'une fois par round, et revient au round suivant
package combat.combattant;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SpecialUneFoisParRoundTest {

    private final Combattant combattant = new Combattant(1000, Physique.X_DEPART_J1, new SourceModifiable());

    @Test
    void auDebutDuRoundLeSpecialEstDisponible() {
        assertTrue(combattant.specialDisponible());
    }

    @Test
    void ilNeSertQuUneFois() {
        assertTrue(combattant.utiliserSpecial());

        assertFalse(combattant.specialDisponible());
        assertFalse(combattant.utiliserSpecial());
    }

    @Test
    void ilRevientAuRoundSuivant() {
        combattant.utiliserSpecial();

        combattant.nouveauRound();

        assertTrue(combattant.specialDisponible());
    }
}
