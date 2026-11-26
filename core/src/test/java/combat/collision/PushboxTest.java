// PushboxTest.java — issue #15
// Package : combat.collision
// Rôle : tests des pushbox : les corps ne se traversent pas, le mur, la poussée
package combat.collision;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import combat.combattant.Combattant;
import combat.combattant.Physique;
import combat.inputs.EntreeJeu;
import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class PushboxTest {

    private static final float DEMI_CORPS = Physique.LARGEUR_CORPS / 2; // 40

    // Les touches que « tiennent » les deux joueurs
    private final Set<EntreeJeu> touchesJ1 = EnumSet.noneOf(EntreeJeu.class);
    private final Set<EntreeJeu> touchesJ2 = EnumSet.noneOf(EntreeJeu.class);

    private Combattant j1;
    private Combattant j2;

    /** Place les deux combattants face à face, J1 à gauche et J2 à droite. */
    private void placer(float x1, float x2) {
        j1 = new Combattant(1000, x1, () -> EnumSet.copyOf(touchesJ1));
        j2 = new Combattant(1000, x2, () -> EnumSet.copyOf(touchesJ2));
        j1.regarderVers(x2);
        j2.regarderVers(x1);
    }

    /** Un tick, dans l'ordre du moteur : touches, états, puis pushbox. */
    private void jouerTicks(int nombre) {
        for (int i = 0; i < nombre; i++) {
            j1.lireEntrees();
            j2.lireEntrees();
            j1.tick();
            j2.tick();
            DetecteurCollisions.separer(j1, j2);
        }
    }

    @Test
    void deuxCorpsQuiSeRecouvrentSontEcartesChacunDeLaMoitie() {
        // 1. Préparer : corps de 560 à 640 et de 620 à 700, ils se recouvrent de 20
        placer(600, 660);

        // 2. Agir
        DetecteurCollisions.separer(j1, j2);

        // 3. Vérifier : chacun recule de 10, ils sont maintenant bord contre bord (en 630)
        assertEquals(590, j1.x());
        assertEquals(670, j2.x());
        assertFalse(j1.pushbox().chevauche(j2.pushbox()));
    }

    @Test
    void lOrdreDesParametresNeComptePas() {
        placer(600, 660);

        DetecteurCollisions.separer(j2, j1);

        assertEquals(590, j1.x());
        assertEquals(670, j2.x());
    }

    @Test
    void deuxCorpsEloignesNeBougentPas() {
        placer(Physique.X_DEPART_J1, Physique.X_DEPART_J2);

        DetecteurCollisions.separer(j1, j2);

        assertEquals(Physique.X_DEPART_J1, j1.x());
        assertEquals(Physique.X_DEPART_J2, j2.x());
    }

    @Test
    void bordContreBordIlsNeBougentPas() {
        // Corps de 560 à 640 et de 640 à 720
        placer(600, 680);

        DetecteurCollisions.separer(j1, j2);

        assertEquals(600, j1.x());
        assertEquals(680, j2.x());
    }

    @Test
    void contreLeMurCestLAutreQuiReculeDeTout() {
        // J1 collé au mur de gauche (x = 40), J2 le recouvre de 20
        placer(DEMI_CORPS, DEMI_CORPS + 60);

        DetecteurCollisions.separer(j1, j2);

        assertEquals(DEMI_CORPS, j1.x(), "le mur l'empêche de reculer");
        assertEquals(DEMI_CORPS + 80, j2.x(), "l'autre recule des 20");
    }

    @Test
    void enMarchantIlPousseLAutreAMoitieDeSaVitesse() {
        // GDD § 5.2 : celui qui avance pousse l'autre à la moitié de sa vitesse
        placer(600, 680); // bord contre bord
        touchesJ1.add(EntreeJeu.DROITE); // J1 avance (4 px/tick)

        jouerTicks(11); // tick 1 : Debout → Marche, puis 10 ticks de marche

        // 10 ticks × 4 px = 40 px de marche, partagés en deux : chacun bouge de 20
        assertEquals(680 + 20, j2.x());
        assertEquals(600 + 20, j1.x());
    }

    @Test
    void enMarchantLUnVersLAutreIlsNeSeTraversentJamais() {
        placer(Physique.X_DEPART_J1, Physique.X_DEPART_J2);
        touchesJ1.add(EntreeJeu.DROITE); // J1 avance
        touchesJ2.add(EntreeJeu.GAUCHE); // J2 avance aussi

        for (int tick = 0; tick < 300; tick++) {
            jouerTicks(1);
            assertTrue(j1.x() < j2.x(), "J1 reste à gauche (tick " + tick + ")");
            assertFalse(j1.pushbox().chevauche(j2.pushbox()), "pas de recouvrement (tick " + tick + ")");
        }
    }

    @Test
    void enLAirAuDessusDeLAdversaireIlNeLePoussePas() {
        // 1. Préparer : J1 loin de J2, il saute droit et monte au-dessus de 40 px
        placer(600, 900);
        touchesJ1.add(EntreeJeu.HAUT);
        jouerTicks(1);
        touchesJ1.clear();
        jouerTicks(4);
        assertTrue(j1.y() > Physique.HAUTEUR_SANS_POUSSEE);

        // 2. Agir : on le place juste au-dessus de J2, les deux corps se recouvrent en x
        j1.deplacer(280);
        DetecteurCollisions.separer(j1, j2);

        // 3. Vérifier : personne n'a été poussé
        assertEquals(880, j1.x());
        assertEquals(900, j2.x());
    }

    @Test
    void laVerificationEnLAirSEffectueDesDeuxCotes() {
        // Miroir du test précédent : cette fois c'est J2 (à droite) qui est en l'air
        placer(600, 900);
        touchesJ2.add(EntreeJeu.HAUT);
        jouerTicks(1);
        touchesJ2.clear();
        jouerTicks(4);
        assertTrue(j2.y() > Physique.HAUTEUR_SANS_POUSSEE);

        j2.deplacer(-280);
        DetecteurCollisions.separer(j1, j2);

        assertEquals(600, j1.x());
        assertEquals(620, j2.x());
    }

    @Test
    void unSautAvantColleALAdversairePasseParDessus() {
        // 1. Préparer : collés (bord contre bord), J1 saute vers l'avant
        placer(600, 680);
        touchesJ1.add(EntreeJeu.HAUT);
        touchesJ1.add(EntreeJeu.DROITE);

        // 2. Agir : le saut part au premier tick, puis on lâche tout jusqu'après l'atterrissage
        jouerTicksAvecRegard(1);
        touchesJ1.clear();
        jouerTicksAvecRegard(50);

        // 3. Vérifier : J1 est passé à droite de J2, ils ne se recouvrent pas et se regardent
        assertTrue(j1.x() > j2.x());
        assertFalse(j1.pushbox().chevauche(j2.pushbox()));
        assertFalse(j1.regardeVersDroite());
        assertTrue(j2.regardeVersDroite());
    }

    /** Comme jouerTicks, mais avec tout le travail des collisions : pushbox puis demi-tour. */
    private void jouerTicksAvecRegard(int nombre) {
        for (int i = 0; i < nombre; i++) {
            j1.lireEntrees();
            j2.lireEntrees();
            j1.tick();
            j2.tick();
            DetecteurCollisions.resoudre(j1, j2);
        }
    }
}
