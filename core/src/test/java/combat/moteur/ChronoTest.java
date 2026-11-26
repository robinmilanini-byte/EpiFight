// ChronoTest.java — issue #11
// Package : combat.moteur
// Rôle : tests du chronomètre d'un round (99 s = 5940 ticks)
package combat.moteur;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ChronoTest {

    @Test
    void unChronoNeufAffiche99() {
        Chrono chrono = new Chrono(99);

        assertEquals(99, chrono.secondesRestantes());
    }

    @Test
    void apres60TicksIlAffiche98() {
        Chrono chrono = new Chrono(99);

        for (int i = 0; i < 60; i++) {
            chrono.tick();
        }

        assertEquals(98, chrono.secondesRestantes());
    }

    @Test
    void apres5940TicksIlEstFini() {
        Chrono chrono = new Chrono(99);

        for (int i = 0; i < 5940; i++) {
            chrono.tick();
        }

        assertTrue(chrono.estFini());
    }

    @Test
    void aZeroIlNeDescendPasPlusBas() {
        Chrono chrono = new Chrono(99);

        for (int i = 0; i < 5940; i++) {
            chrono.tick();
        }
        chrono.tick();
        chrono.tick();

        assertEquals(0, chrono.secondesRestantes(), "resté à 0 après la fin");
    }
}
