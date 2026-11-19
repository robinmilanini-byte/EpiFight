// ATerreTest.java — issue #21
// Package : combat.combattant
// Rôle : tests du combattant à terre après un coup qui fait tomber (le spécial) : invulnérable, puis il se relève
package combat.combattant;

import static combat.combattant.SourceModifiable.jouerTicks;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import combat.collision.Boite;
import combat.coup.Coup;
import combat.coup.CoupsNormaux;
import combat.coup.FrameData;
import combat.coup.Hauteur;
import combat.inputs.EntreeJeu;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ATerreTest {

    /** Un coup qui fait tomber, comme le spécial : 120 ticks de hitstun. */
    private static final Coup SPECIAL = new Coup(new FrameData(1, 1, 1, 120, 20, 20), 100, 0,
            Hauteur.MILIEU, new Boite(0, 0, 1, 1));
    private static final Coup POING = CoupsNormaux.POSEIDON.auSol(EntreeJeu.POING_LEGER, false);

    private Combattant combattant;
    private Combattant attaquant;

    @BeforeEach
    void preparer() {
        combattant = new Combattant(1000, Physique.X_DEPART_J2, new SourceModifiable());
        attaquant = new Combattant(1000, Physique.X_DEPART_J1, new SourceModifiable());
    }

    @Test
    void unCoupQuiFaitTomberLeMetATerreEtInvulnerable() {
        combattant.subirCoup(SPECIAL, attaquant, true);

        Touche touche = assertInstanceOf(Touche.class, combattant.etat());
        assertTrue(touche.estATerre());
        assertTrue(combattant.estInvulnerable());
        assertEquals(900, combattant.vie());
    }

    @Test
    void aTerreIlNeRecoitPlusDeCoups() {
        combattant.subirCoup(SPECIAL, attaquant, true);
        float x = combattant.x();

        boolean bloque = combattant.subirCoup(POING, attaquant);

        assertFalse(bloque);
        assertEquals(900, combattant.vie());
        assertEquals(x, combattant.x());   // pas de recul non plus
    }

    @Test
    void ilSeReleveALaFinDuHitstunEtRedevientVulnerable() {
        combattant.subirCoup(SPECIAL, attaquant, true);

        jouerTicks(combattant, 119);
        assertTrue(combattant.estInvulnerable());

        jouerTicks(combattant, 1);
        assertInstanceOf(Debout.class, combattant.etat());
        assertFalse(combattant.estInvulnerable());
    }

    @Test
    void unCoupNormalNeFaitPasTomber() {
        combattant.subirCoup(POING, attaquant);

        assertFalse(assertInstanceOf(Touche.class, combattant.etat()).estATerre());
        assertFalse(combattant.estInvulnerable());
    }
}
