// MatchTest.java — issue #11
// Package : combat.moteur
// Rôle : tests du match : rounds, chrono, K.O.
package combat.moteur;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MatchTest {

    private static final int TICKS_ROUND = Match.DUREE_ROUND_SECONDES * Chrono.TICKS_PAR_SECONDE;

    /** Un combattant pour les tests : on règle sa vie à la main et on compte les appels. */
    private static class FauxParticipant implements Participant {
        final int max;
        int vie;
        int lectures;
        int ticks;
        int nouveauxRounds;

        FauxParticipant(int max) {
            this.max = max;
        }

        @Override
        public void lireEntrees() {
            lectures++;
        }

        @Override
        public void tick() {
            ticks++;
        }

        @Override
        public int vie() {
            return vie;
        }

        @Override
        public int vieMax() {
            return max;
        }

        @Override
        public void nouveauRound() {
            vie = max;
            nouveauxRounds++;
        }

        @Override
        public float x() {
            return 0f;
        }

        @Override
        public float y() {
            return 0f;
        }

        @Override
        public float largeurCorps() {
            return 100f; // Valeur fictive ou constante de test
        }

        @Override
        public float hauteurCorps() {
            return 200f; // Valeur fictive ou constante de test
        }
    }

    /** Note les événements reçus, dans l'ordre. */
    private static class Journal implements EcouteurMatch {
        final List<String> evenements = new ArrayList<>();

        @Override
        public void debutRound(int numero) {
            evenements.add("round " + numero);
        }

        @Override
        public void debutCombat() {
            evenements.add("combat");
        }

        @Override
        public void finRound(ResultatRound resultat) {
            evenements.add("fin round " + resultat.numero() + " " + resultat.cause());
        }

        @Override
        public void finMatch(Camp vainqueur) {
            evenements.add("fin match " + vainqueur);
        }
    }

    private FauxParticipant j1;
    private FauxParticipant j2;
    private Match match;

    @BeforeEach
    void creerMatch() {
        j1 = new FauxParticipant(1000);
        j2 = new FauxParticipant(1000);
        match = new Match(j1, j2);
    }

    private void avancer(int ticks) {
        for (int i = 0; i < ticks; i++) {
            match.tick();
        }
    }

    private void passerIntro() {
        avancer(Match.TICKS_INTRO);
    }

    @Test
    void unMatchEnCoursNEstPasNul() {
        // Avant la fin, estNul() répond faux sans même chercher un vainqueur
        assertFalse(match.estNul());
        assertFalse(match.estFini());
    }

    @Test
    void unRoundGagneNEstPasNul() {
        jouerRound("J1");

        assertFalse(match.resultats().get(0).estNul());
        assertEquals(Camp.J1, match.resultats().get(0).vainqueur());
    }

    /** Joue un round entier : « J1 » ou « J2 » gagne par K.O., « nul » = double K.O. */
    private void jouerRound(String issue) {
        passerIntro();
        switch (issue) {
            case "J1" -> j2.vie = 0;
            case "J2" -> j1.vie = 0;
            default -> {
                j1.vie = 0;
                j2.vie = 0;
            }
        }
        match.tick();
        if (!match.estFini()) {
            avancer(Match.TICKS_FIN_ROUND);
        }
    }

    // --- Début du match et intro ---

    @Test
    void unMatchNeufEstEnIntroDuRound1AvecLaVieAuMax() {
        assertEquals(Match.Phase.INTRO, match.phase());
        assertEquals(1, match.numeroRound());
        assertEquals(99, match.secondesRestantes());
        assertEquals(1000, j1.vie);
        assertEquals(1000, j2.vie);
    }

    @Test
    void pendantLIntroLesCombattantsSontFigesEtLeChronoArrete() {
        avancer(Match.TICKS_INTRO - 1);

        assertEquals(Match.Phase.INTRO, match.phase());
        assertEquals(0, j1.ticks);
        assertEquals(99, match.secondesRestantes());
        assertEquals(Match.TICKS_INTRO - 1, j1.lectures, "les touches sont lues même pendant l'intro");
    }

    @Test
    void apresLIntroLeCombatCommence() {
        passerIntro();
        assertEquals(Match.Phase.COMBAT, match.phase());

        match.tick();
        assertEquals(1, j1.ticks);
        assertEquals(1, j2.ticks);
    }

    // --- Fin d'un round ---

    @Test
    void unKoDonneLeRoundALAutre() {
        passerIntro();
        j2.vie = 0;
        match.tick();

        ResultatRound resultat = match.resultats().get(0);
        assertEquals(CauseFinRound.KO, resultat.cause());
        assertEquals(Camp.J1, resultat.vainqueur());
        assertEquals(1, match.points(Camp.J1));
        assertEquals(0, match.points(Camp.J2));
        assertEquals(Match.Phase.FIN_ROUND, match.phase());
    }

    @Test
    void uneVieNegativeCompteCommeUnKo() {
        passerIntro();
        j1.vie = -40;
        match.tick();

        assertEquals(Camp.J2, match.resultats().get(0).vainqueur());
    }

    @Test
    void unDoubleKoEstNulEtDonneUnPointAChacun() {
        passerIntro();
        j1.vie = 0;
        j2.vie = 0;
        match.tick();

        ResultatRound resultat = match.resultats().get(0);
        assertEquals(CauseFinRound.DOUBLE_KO, resultat.cause());
        assertTrue(resultat.estNul());
        assertEquals(1, match.points(Camp.J1));
        assertEquals(1, match.points(Camp.J2));
    }

    @Test
    void auTempsLePlusHautPourcentageGagneEtPasLaPlusHauteVie() {
        // 600 sur 850 (70,6 %) vaut mieux que 700 sur 1200 (58,3 %) : exemple du GDD.
        j1 = new FauxParticipant(850);
        j2 = new FauxParticipant(1200);
        match = new Match(j1, j2);
        passerIntro();
        j1.vie = 600;
        j2.vie = 700;

        avancer(TICKS_ROUND);

        ResultatRound resultat = match.resultats().get(0);
        assertEquals(CauseFinRound.TEMPS_ECOULE, resultat.cause());
        assertEquals(Camp.J1, resultat.vainqueur());
        assertEquals(0, match.secondesRestantes());
    }

    @Test
    void auTempsJ2PeutGagner() {
        passerIntro();
        j1.vie = 300;
        j2.vie = 301;

        avancer(TICKS_ROUND);

        assertEquals(Camp.J2, match.resultats().get(0).vainqueur());
    }

    @Test
    void leRoundNeFinitPasUnTickAvantLaFinDuChrono() {
        passerIntro();
        avancer(TICKS_ROUND - 1);

        assertEquals(Match.Phase.COMBAT, match.phase());
        assertEquals(1, match.secondesRestantes());

        match.tick();
        assertEquals(Match.Phase.FIN_ROUND, match.phase());
    }

    @Test
    void auTempsDesPourcentagesEgauxDonnentUnRoundNul() {
        // 500 sur 1000 et 600 sur 1200 : 50 % chacun.
        j2 = new FauxParticipant(1200);
        match = new Match(j1, j2);
        passerIntro();
        j1.vie = 500;
        j2.vie = 600;

        avancer(TICKS_ROUND);

        ResultatRound resultat = match.resultats().get(0);
        assertEquals(CauseFinRound.EGALITE_AU_TEMPS, resultat.cause());
        assertTrue(resultat.estNul());
        assertEquals(1, match.points(Camp.J1));
        assertEquals(1, match.points(Camp.J2));
    }

    @Test
    void unKoAuDernierTickPasseAvantLeTempsEcoule() {
        passerIntro();
        avancer(TICKS_ROUND - 1);
        j1.vie = 0;
        match.tick();

        assertEquals(CauseFinRound.KO, match.resultats().get(0).cause());
    }

    // --- Entre deux rounds ---

    @Test
    void apresLaPauseDeFinDeRoundLeRoundSuivantRepartAZero() {
        jouerRound("J1");

        assertEquals(2, match.numeroRound());
        assertEquals(Match.Phase.INTRO, match.phase());
        assertEquals(99, match.secondesRestantes());
        assertEquals(1000, j2.vie, "la vie revient au maximum");
        assertEquals(2, j2.nouveauxRounds);
    }

    @Test
    void pendantLaPauseDeFinDeRoundLesCombattantsSontFiges() {
        passerIntro();
        j2.vie = 0;
        match.tick();
        int ticksAvant = j1.ticks;

        avancer(Match.TICKS_FIN_ROUND - 1);

        assertEquals(Match.Phase.FIN_ROUND, match.phase());
        assertEquals(ticksAvant, j1.ticks);
    }

    // --- Gel (hitstop) ---

    @Test
    void pendantLeGelSeulesLesTouchesSontLues() {
        passerIntro();
        match.geler(5);
        int lecturesAvant = j1.lectures;

        avancer(5);

        assertEquals(0, j1.ticks);
        assertEquals(lecturesAvant + 5, j1.lectures);
        assertEquals(99, match.secondesRestantes());
        assertFalse(match.estGele());

        match.tick();
        assertEquals(1, j1.ticks);
    }

    @Test
    void unGelPlusCourtNeRaccourcitPasLeGelEnCours() {
        match.geler(8);
        match.geler(3);
        avancer(7);

        assertTrue(match.estGele());
    }

    // --- Fin du match (table d'exemples du GDD § 4) ---

    @ParameterizedTest(name = "{0} → {1}")
    @CsvSource({
        "J1 J1,             J1",
        "J1 J2 J2,          J2",
        "J1 nul,            J1",
        "nul J2,            J2",
        "J1 J2 nul J1,      J1",
        "J1 J2 nul J2,      J2",
        "nul nul J1,        J1",
        "nul nul nul nul,   nul",
        "J1 J2 nul nul nul, nul"
    })
    void exemplesDeFinDeMatch(String rounds, String attendu) {
        String[] issues = rounds.split(" ");
        for (int i = 0; i < issues.length; i++) {
            assertFalse(match.estFini(), "le match ne doit pas finir avant le round " + (i + 1));
            jouerRound(issues[i]);
        }

        assertTrue(match.estFini());
        assertEquals(Match.Phase.FIN_MATCH, match.phase());
        assertEquals(issues.length, match.resultats().size());
        if (attendu.equals("nul")) {
            assertTrue(match.estNul());
            assertNull(match.vainqueur());
        } else {
            assertFalse(match.estNul());
            assertEquals(Camp.valueOf(attendu), match.vainqueur());
        }
    }

    @Test
    void unNulA1Partout2DonneUnRoundDecisif() {
        jouerRound("J1");
        jouerRound("J2");
        assertFalse(match.estRoundDecisif());

        jouerRound("nul");

        assertTrue(match.estRoundDecisif());
        assertFalse(match.estFini());
        assertEquals(2, match.points(Camp.J1));
        assertEquals(2, match.points(Camp.J2));
    }

    @Test
    void unNulEnRoundDecisifNeDonnePlusDePoint() {
        jouerRound("J1");
        jouerRound("J2");
        jouerRound("nul");
        jouerRound("nul");

        assertEquals(2, match.points(Camp.J1));
        assertEquals(2, match.points(Camp.J2));
    }

    @Test
    void unMatchFiniNeBougePlus() {
        jouerRound("J1");
        jouerRound("J1");
        int lectures = j1.lectures;

        avancer(500);

        assertEquals(lectures, j1.lectures);
        assertEquals(Match.Phase.FIN_MATCH, match.phase());
    }

    // --- Écouteurs (patron Observateur) ---

    @Test
    void lesEcouteursSontPrevenusDansLOrdre() {
        Journal journal = new Journal();
        match.ajouterEcouteur(journal);

        jouerRound("J2");
        jouerRound("J2");

        assertEquals(List.of(
                "round 1", "combat", "fin round 1 KO",
                "round 2", "combat", "fin round 2 KO",
                "fin match J2"),
            journal.evenements);
    }

    @Test
    void unEcouteurVideNeCassePas() {
        match.ajouterEcouteur(new EcouteurMatch() { });

        jouerRound("nul");
        jouerRound("J1");

        assertEquals(Camp.J1, match.vainqueur());
    }

    // --- L'étape des collisions (#15) ---

    /** Combien de fois la fausse étape a été appelée, et ce qu'elle a vu. */
    private int appelsEtape;
    private int ticksJ1VusParLEtape;

    /** Une fausse étape : elle compte ses appels et demande un gel de « gel » ticks au premier. */
    private Match matchAvecEtape(int gel) {
        return new Match(j1, j2, () -> {
            appelsEtape++;
            ticksJ1VusParLEtape = j1.ticks;
            return appelsEtape == 1 ? gel : 0;
        });
    }

    @Test
    void pendantLIntroLEtapeCollisionsNEstPasAppelee() {
        // 1. Préparer : un match avec une étape qui ne gèle pas
        match = matchAvecEtape(0);

        // 2. Agir : toute l'intro
        passerIntro();

        // 3. Vérifier : les combattants sont figés, pas de collisions
        assertEquals(0, appelsEtape);
    }

    @Test
    void lEtapeCollisionsEstAppeleeUneFoisParTickDeCombat() {
        match = matchAvecEtape(0);
        passerIntro();

        avancer(10);

        assertEquals(10, appelsEtape);
    }

    @Test
    void lEtapeCollisionsVientApresLesEtats() {
        // Ordre du tick (GDD § 5.1) : 3. états, puis 4. collisions
        match = matchAvecEtape(0);
        passerIntro();

        avancer(1);

        assertEquals(1, ticksJ1VusParLEtape, "l'étape voit les combattants qui viennent de bouger");
    }

    @Test
    void lEtapeCollisionsVientAvantLArbitre() {
        // Un coup fatal pendant l'étape doit être vu par l'arbitre au même tick
        match = new Match(j1, j2, () -> {
            j2.vie = 0;
            return 0;
        });
        passerIntro();

        avancer(1);

        assertEquals(Match.Phase.FIN_ROUND, match.phase());
        assertEquals(1, match.points(Camp.J1));
    }

    @Test
    void siUnCoupToucheLeMatchGeleDuHitstop() {
        // La fausse étape renvoie 6 au premier tick de combat, comme un poing léger qui touche
        match = matchAvecEtape(6);
        passerIntro();
        avancer(1);
        assertTrue(match.estGele());
        int ticksAvantGel = j1.ticks;

        // 6 ticks de gel : personne ne bouge, pas de collisions
        avancer(6);
        assertEquals(ticksAvantGel, j1.ticks);
        assertEquals(1, appelsEtape);
        assertFalse(match.estGele());

        // Le tick suivant, tout repart
        avancer(1);
        assertEquals(ticksAvantGel + 1, j1.ticks);
        assertEquals(2, appelsEtape);
    }

    @Test
    void sansEtapeLeMatchMarcheCommeAvant() {
        // new Match(j1, j2) : une étape qui ne fait rien
        passerIntro();

        avancer(10);

        assertFalse(match.estGele());
        assertEquals(10, j1.ticks);
    }

    // --- Debug (#18) : numéro du tick et gel restant ---

    @Test
    void leCompteurDeTicksAvanceDeUnParTick() {
        avancer(10);

        assertEquals(10, match.ticksRound());
    }

    @Test
    void pendantLeGelLeGelDescendMaisLeCompteurAvanceQuandMeme() {
        match.geler(5);
        avancer(2);

        assertEquals(3, match.gelRestant(), "5 - 2 = 3");
        assertEquals(2, match.ticksRound(), "les ticks gelés comptent aussi");
    }

    @Test
    void leCompteurDeTicksRepartAZeroAuRoundSuivant() {
        jouerRound("J1");

        assertEquals(2, match.numeroRound());
        assertEquals(0, match.ticksRound());
    }
}
