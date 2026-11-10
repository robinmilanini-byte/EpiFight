// FrameDataTest.java — issue #13
// Package : combat.coup
// Rôle : tests de la frame data : durée totale, frames actives au tick près
package combat.coup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FrameDataTest {

    // Poing debout de Poséidon (GDD § 5.3) :
    // démarrage 4, actif 3, récupération 8, hitstun 14, blockstun 10, hitstop 6
    private final FrameData poing = new FrameData(4, 3, 8, 14, 10, 6);

    @Test
    void laDureeTotaleEstLaSommeDesTroisPhases() {
        // 4 + 3 + 8
        assertEquals(15, poing.dureeTotale());
    }

    @Test
    void leCoupEstActifExactementAuxTicks5A7() {
        // Le tick 1 est le premier tick du coup
        assertFalse(poing.estActif(4)); // dernier tick de démarrage
        assertTrue(poing.estActif(5));  // premier tick actif
        assertTrue(poing.estActif(7));  // dernier tick actif
        assertFalse(poing.estActif(8)); // premier tick de récupération
    }
}
