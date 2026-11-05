// CombattantTest.java — issue #12
// Package : combat.combattant
// Rôle : tests de la machine à états
package combat.combattant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.junit.jupiter.api.Test;

class CombattantTest {

    @Test
    void unCombattantNeufEstDeboutAvecTouteSaVie() {
        // 1. Préparer : un combattant avec 1000 de vie
        Combattant combattant = new Combattant(1000);

        // 2. Vérifier : son état est Debout
        assertInstanceOf(Debout.class, combattant.etat());
        // et sa vie est au maximum (attendu d'abord, obtenu ensuite)
        assertEquals(1000, combattant.vie());
    }

    @Test
    void apresUnTickIlResteDebout() {
        // 1. Préparer
        Combattant combattant = new Combattant(1000);

        // 2. Agir : un tick
        combattant.tick();

        // 3. Vérifier : toujours Debout
        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void apresNouveauRoundLaVieRevientAuMax() {
        // 1. Préparer : un combattant touché
        Combattant combattant = new Combattant(1000);
        combattant.subirDegats(300);
        assertEquals(700, combattant.vie());

        // 2. Agir : nouveau round
        combattant.nouveauRound();

        // 3. Vérifier : vie au max
        assertEquals(1000, combattant.vie());
    }
}
