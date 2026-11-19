// PoseTest.java — refactor : poses des états
// Package : combat.combattant
// Rôle : chaque état donne la bonne pose ; la pose suit l'état réel du combattant
package combat.combattant;

import static combat.combattant.SourceModifiable.jouerTicks;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import combat.coup.Coup;
import combat.coup.CoupsNormaux;
import combat.inputs.EntreeJeu;
import org.junit.jupiter.api.Test;

class PoseTest {

    @Test
    void chaqueEtatDonneSaPose() {
        assertEquals(Pose.DEBOUT, new Debout().pose());
        assertEquals(Pose.MARCHE, new Marche().pose());
        assertEquals(Pose.ACCROUPI, new Accroupi().pose());
        assertEquals(Pose.SAUT, new Saut(0f).pose());
        assertEquals(Pose.GARDE, new Garde(10, false).pose());
        assertEquals(Pose.TOUCHE, new Touche(10).pose());
        assertEquals(Pose.KO, new KO().pose());
        assertEquals(Pose.VICTOIRE, new Victoire().pose());
        assertEquals(Pose.DASH, new Dash(1).pose());
    }

    @Test
    void lesAttaquesAuSolEtEnLAirOntLaPoseAttaqueEtUnTickCourant() {
        Coup coup = CoupsNormaux.POSEIDON.auSol(EntreeJeu.POING_LEGER, false);
        EtatAttaque sol = new Attaque(coup, false);
        EtatAttaque air = new AttaqueSautee(coup, 0f);

        assertEquals(Pose.ATTAQUE, sol.pose());
        assertEquals(Pose.ATTAQUE, air.pose());
        assertEquals(1, sol.tickCourant());
        assertEquals(1, air.tickCourant());
    }

    @Test
    void laPoseSuitLEtatDuCombattant() {
        SourceModifiable source = new SourceModifiable();
        Combattant combattant = new Combattant(1000, Physique.X_DEPART_J1, source);
        assertEquals(Pose.DEBOUT, combattant.etat().pose());

        source.appuyer(EntreeJeu.BAS);
        jouerTicks(combattant, 1);
        assertEquals(Pose.ACCROUPI, combattant.etat().pose());

        source.toutRelacher();
        source.appuyer(EntreeJeu.POING_LEGER);
        jouerTicks(combattant, 1);
        assertInstanceOf(EtatAttaque.class, combattant.etat());
        assertEquals(Pose.ATTAQUE, combattant.etat().pose());
    }
}
