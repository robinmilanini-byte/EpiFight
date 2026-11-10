// CollisionsDansLeMatchTest.java — issue #15
// Package : combat.collision
// Rôle : test d'intégration : de vrais combattants dans un vrai Match, avec les collisions branchées
package combat.collision;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import combat.combattant.Combattant;
import combat.combattant.Touche;
import combat.coup.Coup;
import combat.coup.CoupsNormaux;
import combat.inputs.EntreeJeu;
import combat.moteur.Match;
import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CollisionsDansLeMatchTest {

    private static final Coup POING = CoupsNormaux.POSEIDON.auSol(EntreeJeu.POING_LEGER, false);

    private final Set<EntreeJeu> touchesJ1 = EnumSet.noneOf(EntreeJeu.class);
    private final Set<EntreeJeu> touchesJ2 = EnumSet.noneOf(EntreeJeu.class);

    private Combattant j1;
    private Combattant j2;
    private Match match;

    @BeforeEach
    void preparer() {
        // À portée de poing léger : J1 en 600, J2 en 680
        j1 = new Combattant(1000, 600, () -> EnumSet.copyOf(touchesJ1));
        j2 = new Combattant(1000, 680, () -> EnumSet.copyOf(touchesJ2));
        // Ce que fera le jeu : le Match reçoit l'étape des collisions
        match = new Match(j1, j2, () -> DetecteurCollisions.resoudre(j1, j2));
        jouer(Match.TICKS_INTRO);
    }

    private void jouer(int ticks) {
        for (int i = 0; i < ticks; i++) {
            match.tick();
        }
    }

    @Test
    void dansUnVraiMatchLePoingToucheEtLeJeuGele() {
        touchesJ1.add(EntreeJeu.POING_LEGER);

        jouer(5); // tick 5 du coup : premier tick actif

        assertEquals(1000 - POING.degats(), j2.vie());
        assertInstanceOf(Touche.class, j2.etat());
        assertTrue(match.estGele());

        jouer(POING.frameData().hitstop());
        assertFalse(match.estGele(), "le gel dure exactement le hitstop du coup");
    }

    @Test
    void dansUnVraiMatchIlsNeSeTraversentPas() {
        touchesJ1.add(EntreeJeu.DROITE);
        touchesJ2.add(EntreeJeu.GAUCHE);

        jouer(120);

        assertTrue(j1.x() < j2.x());
        assertFalse(j1.pushbox().chevauche(j2.pushbox()));
    }
}
