// CoupTest.java — issue #13
// Package : combat.coup
// Rôle : tests de la frame data et des dégâts
package combat.coup;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import combat.collision.Boite;
import org.junit.jupiter.api.Test;

class CoupTest {

    // Poing debout de Poséidon (GDD § 5.3)
    private static final FrameData POING = new FrameData(4, 3, 8, 14, 10, 6);

    @Test
    void unCoupMilieuEstBloqueParLesDeuxGardes() {
        Coup coup = new Coup(POING, 40, 20, Hauteur.MILIEU, new Boite(30, 140, 50, 20));

        assertTrue(coup.estBloque(false)); // garde debout
        assertTrue(coup.estBloque(true));  // garde accroupie
    }

    @Test
    void unCoupBasNEstBloqueQuAccroupi() {
        Coup coup = new Coup(POING, 40, 20, Hauteur.BAS, new Boite(30, 140, 50, 20));

        assertFalse(coup.estBloque(false)); // garde debout : touché
        assertTrue(coup.estBloque(true));   // garde accroupie : bloqué
    }

    @Test
    void unCoupHautNEstBloqueQueDebout() {
        Coup coup = new Coup(POING, 40, 20, Hauteur.HAUT, new Boite(30, 140, 50, 20));

        assertTrue(coup.estBloque(false)); // garde debout : bloqué
        assertFalse(coup.estBloque(true)); // garde accroupie : touché
    }
}
