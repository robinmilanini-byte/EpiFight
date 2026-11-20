// ZoneSpecialeTest.java — issue #38
// Package : combat.collision
// Rôle : tests de la zone du spécial (demi-cercle autour du lanceur) et de la distance point-boîte
package combat.collision;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import combat.combattant.Combattant;
import combat.combattant.Physique;
import combat.coup.Coup;
import combat.coup.FrameData;
import combat.coup.Hauteur;
import combat.inputs.EntreeJeu;
import java.util.EnumSet;
import org.junit.jupiter.api.Test;

class ZoneSpecialeTest {

    private static final float DEMI_CORPS = Physique.LARGEUR_CORPS / 2;   // 40

    private static Combattant enPosition(float x) {
        return new Combattant(1000, x, () -> EnumSet.noneOf(EntreeJeu.class));
    }

    @Test
    void unPointDansLaBoiteEstADistanceZero() {
        Boite boite = new Boite(100, 0, 80, 200);

        assertEquals(0f, boite.distanceAuPoint(140, 50), 0.001f);
    }

    @Test
    void laDistanceVaAuPointLePlusProcheDuBord() {
        Boite boite = new Boite(100, 0, 80, 200);

        assertEquals(30f, boite.distanceAuPoint(70, 50), 0.001f);    // à gauche : bord en x = 100
        assertEquals(50f, boite.distanceAuPoint(140, 250), 0.001f);  // au-dessus : bord en y = 200
        assertEquals(5f, boite.distanceAuPoint(97, 204), 0.001f);    // en diagonale du coin : 3-4-5
    }

    @Test
    void unAdversaireProcheEstDansLaZone() {
        Combattant lanceur = enPosition(600);
        Combattant cible = enPosition(600 + DEMI_CORPS + Physique.RAYON_SPECIAL - 1);

        assertTrue(DetecteurCollisions.dansLaZoneSpeciale(lanceur, cible));
    }

    @Test
    void unAdversaireTropLoinNEstPasDansLaZone() {
        Combattant lanceur = enPosition(600);
        Combattant cible = enPosition(600 + DEMI_CORPS + Physique.RAYON_SPECIAL + 1);

        assertFalse(DetecteurCollisions.dansLaZoneSpeciale(lanceur, cible));
    }

    @Test
    void laZoneMarcheDesDeuxCotes() {
        Combattant lanceur = enPosition(900);
        Combattant cible = enPosition(900 - DEMI_CORPS - Physique.RAYON_SPECIAL + 1);

        assertTrue(DetecteurCollisions.dansLaZoneSpeciale(lanceur, cible));
    }

    @Test
    void unAdversaireATerreNEstPasTouche() {
        Combattant lanceur = enPosition(600);
        Combattant cible = enPosition(700);
        Coup quiFaitTomber = new Coup(new FrameData(1, 1, 1, 120, 20, 20), 100, 0, Hauteur.MILIEU, new Boite(0, 0, 1, 1));
        cible.subirCoup(quiFaitTomber, lanceur, true);

        assertFalse(DetecteurCollisions.dansLaZoneSpeciale(lanceur, cible));
    }
}
