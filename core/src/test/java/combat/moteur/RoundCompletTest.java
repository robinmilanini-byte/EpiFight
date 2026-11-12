// RoundCompletTest.java — issue #16
// Package : combat.moteur
// Rôle : test d'intégration : un round complet sans fenêtre
package combat.moteur;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import combat.collision.DetecteurCollisions;
import combat.combattant.Combattant;
import combat.combattant.Garde;
import combat.combattant.Physique;
import combat.combattant.SourceEntrees;
import combat.coup.Coup;
import combat.coup.CoupsNormaux;
import combat.inputs.EntreeJeu;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Test d'intégration (guide, partie 17) : deux combattants « en rectangles » jouent un round
 * entier, sans fenêtre ni clavier. Toutes les pièces travaillent ensemble : Match, Combattant,
 * coups, collisions, hitstop et chrono.
 *
 * <p>Chaque joueur suit une {@link Partition} : la liste des touches tenues, tick par tick,
 * comme le rouleau d'un piano mécanique.</p>
 */
class RoundCompletTest {

    private static final Coup POING = CoupsNormaux.POSEIDON.auSol(EntreeJeu.POING_LEGER, false);

    /** Ticks de marche pour que J1 arrive à portée de poing léger (300 px d'écart au départ). */
    private static final int TICKS_POUR_ARRIVER = 50;
    /** Un coup tous les 30 ticks : le coup (15 ticks) et le gel (6) ont le temps de finir. */
    private static final int TICKS_ENTRE_DEUX_COUPS = 30;
    /** Sécurité : au-delà, le round ne finit jamais et le test échoue au lieu de tourner sans fin. */
    private static final int TICKS_MAX = 20_000;

    /**
     * Une source de touches écrite à l'avance : la case n° i donne les touches tenues au tick i.
     * Après la dernière case, plus rien n'est tenu.
     */
    private static final class Partition implements SourceEntrees {

        private final List<Set<EntreeJeu>> parTick = new ArrayList<>();
        private int lecture;

        /** Tient ces touches pendant un certain nombre de ticks (aucune touche : il attend). */
        Partition tenir(int ticks, EntreeJeu... touches) {
            for (int i = 0; i < ticks; i++) {
                Set<EntreeJeu> case_ = EnumSet.noneOf(EntreeJeu.class);
                case_.addAll(List.of(touches));
                parTick.add(case_);
            }
            return this;
        }

        /** Ne touche à rien pendant un certain nombre de ticks. */
        Partition attendre(int ticks) {
            return tenir(ticks);
        }

        /**
         * Frappe plusieurs fois en avançant : le bouton est appuyé 1 tick, puis relâché, et la
         * direction reste tenue tout le temps pour rester au contact.
         */
        Partition frapper(int fois, EntreeJeu bouton, EntreeJeu avant) {
            for (int i = 0; i < fois; i++) {
                tenir(1, avant, bouton);
                tenir(TICKS_ENTRE_DEUX_COUPS - 1, avant);
            }
            return this;
        }

        @Override
        public Set<EntreeJeu> touchesAppuyees() {
            // Le Match lit les touches une fois par tick, même pendant l'intro et le gel
            Set<EntreeJeu> touches = lecture < parTick.size()
                    ? parTick.get(lecture)
                    : EnumSet.noneOf(EntreeJeu.class);
            lecture++;
            return EnumSet.copyOf(touches);
        }
    }

    /** Ce qu'on regarde à la fin du round. */
    private record Bilan(ResultatRound resultat, int vieJ1, int vieJ2, float xJ1, float xJ2,
                         int ticks, int ticksJ2EnGarde) {
    }

    /** Une partition qui commence par l'intro du round (90 ticks où rien ne bouge). */
    private static Partition partition() {
        return new Partition().attendre(Match.TICKS_INTRO);
    }

    /**
     * Joue un round complet : deux vrais combattants, un vrai Match avec les collisions, et on
     * fait tourner les ticks jusqu'au résultat du round 1.
     */
    private static Bilan jouerUnRound(Partition partitionJ1, Partition partitionJ2) {
        Combattant j1 = new Combattant(1000, Physique.X_DEPART_J1, partitionJ1);
        Combattant j2 = new Combattant(1000, Physique.X_DEPART_J2, partitionJ2);
        Match match = new Match(j1, j2, () -> DetecteurCollisions.resoudre(j1, j2));

        int ticks = 0;
        int ticksJ2EnGarde = 0;
        while (match.resultats().isEmpty()) {
            if (ticks == TICKS_MAX) {
                fail("le round ne s'est pas terminé en " + TICKS_MAX + " ticks");
            }
            match.tick();
            ticks++;
            if (j2.etat() instanceof Garde) {
                ticksJ2EnGarde++;
            }
        }
        // On lit tout juste après la fin du round, avant que le round suivant remette la vie à 1000
        return new Bilan(match.resultats().get(0), j1.vie(), j2.vie(), j1.x(), j2.x(),
                ticks, ticksJ2EnGarde);
    }

    @Test
    void j1AvanceEtTapeJusquAuKO() {
        // J1 avance, puis 30 poings légers ; J2 ne fait rien
        Partition j1 = partition()
                .tenir(TICKS_POUR_ARRIVER, EntreeJeu.DROITE)
                .frapper(30, EntreeJeu.POING_LEGER, EntreeJeu.DROITE);

        Bilan bilan = jouerUnRound(j1, partition());

        assertEquals(CauseFinRound.KO, bilan.resultat().cause());
        assertEquals(Camp.J1, bilan.resultat().vainqueur());
        assertEquals(1000, bilan.vieJ1(), "J2 n'a jamais frappé");
        assertEquals(0, bilan.vieJ2());
        // 1000 / 40 = 25 poings : le round finit avant la fin du chrono
        assertTrue(bilan.ticks() < Match.TICKS_INTRO + Match.DUREE_ROUND_SECONDES * Chrono.TICKS_PAR_SECONDE);
    }

    @Test
    void troisCoupsPuisPlusRienJ1GagneAuTemps() {
        Partition j1 = partition()
                .tenir(TICKS_POUR_ARRIVER, EntreeJeu.DROITE)
                .frapper(3, EntreeJeu.POING_LEGER, EntreeJeu.DROITE);

        Bilan bilan = jouerUnRound(j1, partition());

        assertEquals(CauseFinRound.TEMPS_ECOULE, bilan.resultat().cause());
        assertEquals(Camp.J1, bilan.resultat().vainqueur());
        assertEquals(1000, bilan.vieJ1());
        assertEquals(1000 - 3 * POING.degats(), bilan.vieJ2()); // 880
    }

    @Test
    void j2SeGardeToutLeRoundRoundNul() {
        Partition j1 = partition()
                .tenir(TICKS_POUR_ARRIVER, EntreeJeu.DROITE)
                .frapper(150, EntreeJeu.POING_LEGER, EntreeJeu.DROITE);
        // J2 regarde à gauche : son arrière, c'est DROITE. Il recule jusqu'au mur et bloque.
        Partition j2 = partition().tenir(Match.DUREE_ROUND_SECONDES * Chrono.TICKS_PAR_SECONDE * 2,
                EntreeJeu.DROITE);

        Bilan bilan = jouerUnRound(j1, j2);

        assertTrue(bilan.ticksJ2EnGarde() > 0, "J1 a bien frappé, et J2 a bloqué");
        assertEquals(CauseFinRound.EGALITE_AU_TEMPS, bilan.resultat().cause());
        assertTrue(bilan.resultat().estNul());
        assertEquals(1000, bilan.vieJ1());
        assertEquals(1000, bilan.vieJ2(), "un coup bloqué ne retire pas de vie");
    }

    @Test
    void memePartitionMemeResultat() {
        // Un échange : les deux avancent et frappent, chacun avec son coup
        Bilan premier = jouerUnRound(echangeJ1(), echangeJ2());
        Bilan second = jouerUnRound(echangeJ1(), echangeJ2());

        // Le moteur ne dépend que des ticks : même partition, même round, au pixel et au tick près
        assertEquals(premier, second);
        assertTrue(premier.vieJ1() < 1000 || premier.vieJ2() < 1000, "il s'est passé quelque chose");
    }

    private static Partition echangeJ1() {
        return partition()
                .tenir(TICKS_POUR_ARRIVER / 2, EntreeJeu.DROITE)
                .frapper(150, EntreeJeu.POING_LEGER, EntreeJeu.DROITE);
    }

    private static Partition echangeJ2() {
        return partition()
                .tenir(TICKS_POUR_ARRIVER / 2, EntreeJeu.GAUCHE)
                .frapper(150, EntreeJeu.PIED_MOYEN, EntreeJeu.GAUCHE);
    }
}
