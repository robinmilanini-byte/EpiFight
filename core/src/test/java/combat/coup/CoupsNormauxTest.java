// CoupsNormauxTest.java — issue #13
// Package : combat.coup
// Rôle : tests du jeu de coups normaux : choix du coup, frame data de référence de Poséidon
package combat.coup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import combat.inputs.EntreeJeu;
import org.junit.jupiter.api.Test;

class CoupsNormauxTest {

    private final CoupsNormaux coups = CoupsNormaux.POSEIDON;

    @Test
    void auSolLeBoutonEtLaPostureChoisissentLeCoup() {
        assertSame(coups.poing(), coups.auSol(EntreeJeu.POING, false));
        assertSame(coups.pied(), coups.auSol(EntreeJeu.PIED, false));
        assertSame(coups.poingAccroupi(), coups.auSol(EntreeJeu.POING, true));
        assertSame(coups.piedAccroupi(), coups.auSol(EntreeJeu.PIED, true));
    }

    @Test
    void enLAirLeBoutonChoisitLeCoupSaute() {
        assertSame(coups.poingSaute(), coups.enLAir(EntreeJeu.POING));
        assertSame(coups.piedSaute(), coups.enLAir(EntreeJeu.PIED));
    }

    @Test
    void lePoingDePoseidonSuitLeGdd() {
        // GDD § 5.3 : 4 / 3 / 8, 40 de dégâts, hitstun 14, blockstun 10, hitstop 6, milieu
        Coup poing = coups.poing();

        assertEquals(new FrameData(4, 3, 8, 14, 10, 6), poing.frameData());
        assertEquals(40, poing.degats());
        assertEquals(Hauteur.MILIEU, poing.hauteur());
    }

    @Test
    void lesDureesTotalesSuiventLeGdd() {
        assertEquals(15, coups.poing().frameData().dureeTotale());
        assertEquals(28, coups.pied().frameData().dureeTotale());
        assertEquals(17, coups.poingAccroupi().frameData().dureeTotale());
        assertEquals(33, coups.piedAccroupi().frameData().dureeTotale());
    }

    @Test
    void lesCoupsAccroupisSontBasEtLesCoupsSautesSontHauts() {
        assertEquals(Hauteur.BAS, coups.poingAccroupi().hauteur());
        assertEquals(Hauteur.BAS, coups.piedAccroupi().hauteur());
        assertEquals(Hauteur.HAUT, coups.poingSaute().hauteur());
        assertEquals(Hauteur.HAUT, coups.piedSaute().hauteur());
    }
}
