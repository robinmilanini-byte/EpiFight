// HitstopTest.java — issue #13
// Package : combat.moteur
// Rôle : test du hitstop avec de vrais combattants : tout est figé, les touches sont gardées
package combat.moteur;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import combat.combattant.Attaque;
import combat.combattant.Combattant;
import combat.combattant.Physique;
import combat.coup.CoupsNormaux;
import combat.inputs.EntreeJeu;
import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HitstopTest {

    /** Le gel du poing de Poséidon : 6 ticks. */
    private static final int HITSTOP = CoupsNormaux.POSEIDON.auSol(EntreeJeu.POING_LEGER, false).frameData().hitstop();

    /** Les touches que « tient » le joueur 1 ; on les change pendant le test. */
    private final Set<EntreeJeu> touchesJ1 = EnumSet.noneOf(EntreeJeu.class);

    private Combattant j1;
    private Match match;

    @BeforeEach
    void preparer() {
        j1 = new Combattant(1000, Physique.X_DEPART_J1, () -> EnumSet.copyOf(touchesJ1));
        Combattant j2 = new Combattant(1000, Physique.X_DEPART_J2, () -> EnumSet.noneOf(EntreeJeu.class));
        match = new Match(j1, j2);
        jouer(Match.TICKS_INTRO); // « Round 1… Combattez ! »
        assertEquals(Match.Phase.COMBAT, match.phase());
    }

    private void jouer(int ticks) {
        for (int i = 0; i < ticks; i++) {
            match.tick();
        }
    }

    @Test
    void pendantLeGelLeJeuEstFigePuisRepart() {
        touchesJ1.add(EntreeJeu.DROITE);
        jouer(3); // il marche
        float xAvantGel = j1.x();

        match.geler(HITSTOP);
        assertTrue(match.estGele());
        jouer(HITSTOP);
        assertEquals(xAvantGel, j1.x(), "figé pendant le gel");
        assertFalse(match.estGele());

        jouer(1);
        assertEquals(xAvantGel + Physique.VITESSE_AVANT, j1.x(), "il repart après le gel");
    }

    @Test
    void unBoutonAppuyePendantLeGelPartJusteApres() {
        match.geler(HITSTOP);
        jouer(1);
        touchesJ1.add(EntreeJeu.POING_LEGER); // appuyé au 2e tick du gel…
        jouer(1);
        touchesJ1.clear();              // … et relâché tout de suite
        jouer(HITSTOP - 2);

        jouer(1); // premier tick après le gel

        Attaque attaque = assertInstanceOf(Attaque.class, j1.etat());
        assertEquals(1, attaque.tickCourant());
    }
}
