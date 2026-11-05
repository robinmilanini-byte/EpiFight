// CombattantTest.java — issue #12
// Package : combat.combattant
// Rôle : tests de la machine à états
package combat.combattant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import combat.inputs.EntreeJeu;
import java.util.EnumSet;
import org.junit.jupiter.api.Test;

class CombattantTest {

    /** Une source où aucune touche n'est appuyée. */
    private static final SourceEntrees AUCUNE_TOUCHE = () -> EnumSet.noneOf(EntreeJeu.class);

    @Test
    void unCombattantNeufEstDeboutAvecTouteSaVie() {
        // 1. Préparer : un combattant avec 1000 de vie
        Combattant combattant = new Combattant(1000, AUCUNE_TOUCHE);

        // 2. Vérifier : son état est Debout
        assertInstanceOf(Debout.class, combattant.etat());
        // et sa vie est au maximum (attendu d'abord, obtenu ensuite)
        assertEquals(1000, combattant.vie());
    }

    @Test
    void apresUnTickIlResteDebout() {
        // 1. Préparer
        Combattant combattant = new Combattant(1000, AUCUNE_TOUCHE);

        // 2. Agir : un tick
        combattant.tick();

        // 3. Vérifier : toujours Debout
        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void apresNouveauRoundLaVieRevientAuMax() {
        // 1. Préparer : un combattant touché
        Combattant combattant = new Combattant(1000, AUCUNE_TOUCHE);
        combattant.subirDegats(300);
        assertEquals(700, combattant.vie());

        // 2. Agir : nouveau round
        combattant.nouveauRound();

        // 3. Vérifier : vie au max
        assertEquals(1000, combattant.vie());
    }

    @Test
    void apresLectureIlSaitQueDroiteEstAppuyee() {
        // 1. Préparer : une source où DROITE est appuyée
        Combattant combattant = new Combattant(1000, () -> EnumSet.of(EntreeJeu.DROITE));

        // 2. Agir : lire les touches
        combattant.lireEntrees();

        // 3. Vérifier
        assertTrue(combattant.appuie(EntreeJeu.DROITE));
        assertFalse(combattant.appuie(EntreeJeu.GAUCHE));
    }

    @Test
    void sansToucheRienNEstAppuye() {
        Combattant combattant = new Combattant(1000, AUCUNE_TOUCHE);

        combattant.lireEntrees();

        assertFalse(combattant.appuie(EntreeJeu.DROITE));
    }
}
