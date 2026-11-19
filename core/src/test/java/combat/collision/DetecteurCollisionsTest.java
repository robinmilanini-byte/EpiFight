// DetecteurCollisionsTest.java — issue #15
// Package : combat.collision
// Rôle : tests des touches : hitbox active contre hurtbox de l'autre, une touche par coup, échange
package combat.collision;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import combat.combattant.Combattant;
import combat.combattant.Garde;
import combat.combattant.Physique;
import combat.combattant.Touche;
import combat.coup.Coup;
import combat.coup.CoupsNormaux;
import combat.inputs.EntreeJeu;
import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class DetecteurCollisionsTest {

    /** Le poing léger de Poséidon : 40 de dégâts, hitstop 6, actif aux ticks 5 à 7. */
    private static final Coup POING = CoupsNormaux.POSEIDON.auSol(EntreeJeu.POING_LEGER, false);

    // Les touches que « tiennent » les deux joueurs ; on les change pendant le test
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

    /** Un tick, dans l'ordre du moteur : touches, états, puis collisions. */
    private int jouerUnTick() {
        j1.lireEntrees();
        j2.lireEntrees();
        j1.tick();
        j2.tick();
        return DetecteurCollisions.resoudreTouches(j1, j2);
    }

    /** Joue plusieurs ticks et renvoie le gel demandé au dernier. */
    private int jouerTicks(int nombre) {
        int gel = 0;
        for (int i = 0; i < nombre; i++) {
            gel = jouerUnTick();
        }
        return gel;
    }

    @Test
    void deTropLoinLeCoupPartDansLeVide() {
        // 1. Préparer : les positions de départ (300 px d'écart)
        placer(Physique.X_DEPART_J1, Physique.X_DEPART_J2);
        touchesJ1.add(EntreeJeu.POING_LEGER);

        // 2. Agir : tout le coup
        int gel = jouerTicks(15);

        // 3. Vérifier : personne n'est touché, pas de gel
        assertEquals(0, gel);
        assertEquals(1000, j2.vie());
    }

    @Test
    void pendantLeDemarrageRienNeTouche() {
        // J1 en 600, J2 en 680 : à portée de poing léger
        placer(600, 680);
        touchesJ1.add(EntreeJeu.POING_LEGER);

        for (int tick = 1; tick <= 4; tick++) {
            assertEquals(0, jouerUnTick(), "tick " + tick);
        }
        assertEquals(1000, j2.vie());
    }

    @Test
    void aPorteeLePoingToucheAuPremierTickActif() {
        placer(600, 680);
        touchesJ1.add(EntreeJeu.POING_LEGER);
        jouerTicks(4);

        int gel = jouerUnTick(); // tick 5 du coup

        assertEquals(POING.frameData().hitstop(), gel);
        assertEquals(1000 - POING.degats(), j2.vie());
        assertInstanceOf(Touche.class, j2.etat());
    }

    @Test
    void unCoupNeToucheQuUneFois() {
        placer(600, 680);
        touchesJ1.add(EntreeJeu.POING_LEGER);
        jouerTicks(5); // touche au tick 5

        // Ticks 6 et 7 : encore actif, mais il a déjà touché
        assertEquals(0, jouerUnTick());
        assertEquals(0, jouerUnTick());

        assertEquals(1000 - POING.degats(), j2.vie());
    }

    @Test
    void enGardeLeCoupEstBloqueMaisLeJeuGeleQuandMeme() {
        placer(600, 680);
        touchesJ1.add(EntreeJeu.POING_LEGER);
        touchesJ2.add(EntreeJeu.DROITE); // J2 regarde à gauche : DROITE = arrière

        int gel = jouerTicks(5);

        assertEquals(POING.frameData().hitstop(), gel);
        assertEquals(1000, j2.vie());
        assertInstanceOf(Garde.class, j2.etat());
    }

    @Test
    void unCoupNeTouchePasCeluiQuiLeDonne() {
        // Seul en scène : sa hitbox chevauche son propre corps (de 630 à 640), ça ne compte pas
        placer(600, Physique.X_DEPART_J2);
        touchesJ1.add(EntreeJeu.POING_LEGER);

        jouerTicks(15);

        assertEquals(1000, j1.vie());
        assertEquals(1000, j2.vie());
    }

    @Test
    void auMemeTickLesDeuxCoupsPassent() {
        // Échange : les deux appuient en même temps, les deux coups sont actifs au tick 5
        placer(600, 680);
        touchesJ1.add(EntreeJeu.POING_LEGER);
        touchesJ2.add(EntreeJeu.POING_LEGER);

        int gel = jouerTicks(5);

        assertEquals(POING.frameData().hitstop(), gel);
        assertEquals(1000 - POING.degats(), j1.vie());
        assertEquals(1000 - POING.degats(), j2.vie());
        assertInstanceOf(Touche.class, j1.etat());
        assertInstanceOf(Touche.class, j2.etat());
    }

    @Test
    void leReculEloigneCeluiQuiEstTouche() {
        placer(600, 680);
        touchesJ1.add(EntreeJeu.POING_LEGER);

        jouerTicks(5);

        // J1 regarde à droite : J2 est repoussé vers la droite
        assertTrue(j2.x() > 680);
    }

    // --- Toute l'étape 4 du tick ---

    @Test
    void resoudreAppliqueLesTouchesPuisSepareEtTourneLesCombattants() {
        // J2 recouvre J1 et lui tourne le dos (il regarde à droite, comme J1)
        j1 = new Combattant(1000, 600, () -> EnumSet.copyOf(touchesJ1));
        j2 = new Combattant(1000, 660, () -> EnumSet.copyOf(touchesJ2));
        assertTrue(j2.regardeVersDroite());

        int gel = DetecteurCollisions.resoudre(j1, j2);

        assertEquals(0, gel, "personne n'attaque");
        assertEquals(590, j1.x(), "séparés : chacun recule de 10");
        assertEquals(670, j2.x());
        assertTrue(j1.regardeVersDroite(), "J1 regarde J2, à sa droite");
        assertFalse(j2.regardeVersDroite(), "J2 s'est retourné vers J1");
    }

    @Test
    void resoudreRenvoieLeHitstopDuCoupQuiTouche() {
        placer(600, 680);
        touchesJ1.add(EntreeJeu.POING_LEGER);
        for (int i = 0; i < 4; i++) {
            jouerUnTick();
        }
        j1.lireEntrees();
        j2.lireEntrees();
        j1.tick();
        j2.tick();

        int gel = DetecteurCollisions.resoudre(j1, j2); // tick 5 du coup

        assertEquals(POING.frameData().hitstop(), gel);
        assertEquals(1000 - POING.degats(), j2.vie());
    }

    @Test
    void unDefenseurATerreNEstPasTouche() {
        // J2 vient d'être mis à terre (par un spécial) : il est invulnérable
        placer(600, 680);
        Coup special = new Coup(new combat.coup.FrameData(1, 1, 1, 120, 20, 20), 100, 0,
                combat.coup.Hauteur.MILIEU, new combat.collision.Boite(0, 0, 1, 1));
        j2.subirCoup(special, j1, true);
        touchesJ1.add(EntreeJeu.POING_LEGER);

        int gel = jouerTicks(10);   // tout l'actif du poing passe

        assertEquals(0, gel);
        assertEquals(900, j2.vie());
    }
}
