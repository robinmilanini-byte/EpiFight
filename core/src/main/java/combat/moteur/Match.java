// Match.java — issue #11
// Package : combat.moteur
// Rôle : déroulement d'un match : rounds, vainqueur, K.O.
package combat.moteur;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Déroulement d'un match : un tick dans l'ordre fixe, rounds, chrono, K.O. et fin du match.
 *
 * <p>Le match ne connaît pas le temps réel : il avance d'un tick à chaque appel de
 * {@link #tick()} (en jeu, par la {@link BouclePasFixe} ; en test, par une simple boucle).
 * Les règles sont celles du GDD § 4.</p>
 *
 * <p>Ordre d'un tick (GDD § 5.1) :</p>
 * <ol>
 *   <li>les combattants lisent leurs touches (aussi pendant le gel) ;</li>
 *   <li>si le jeu est gelé (hitstop), on décompte le gel et le tick s'arrête là ;</li>
 *   <li>les combattants jouent leur tick ;</li>
 *   <li>collisions ({@link EtapeCollisions}) : coups qui touchent, hitstop, pushbox ;</li>
 *   <li>projectiles (#28) ;</li>
 *   <li>l'arbitre vérifie les règles et prévient les écouteurs.</li>
 * </ol>
 */
public class Match {

    /** Durée d'un round, en secondes. */
    public static final int DUREE_ROUND_SECONDES = 99;
    /** Durée de l'intro d'un round (« Round 1… Combattez ! »), en ticks. */
    public static final int TICKS_INTRO = 90;
    /** Pause entre la fin d'un round et le round suivant, en ticks (4 s : le gagnant a le temps de se montrer, #21). */
    public static final int TICKS_FIN_ROUND = 240;
    /** Points à atteindre pour gagner le match. */
    public static final int POINTS_POUR_GAGNER = 2;
    /** Nombre de rounds décisifs nuls après lequel le match est déclaré nul. */
    public static final int ROUNDS_DECISIFS_NULS_MAX = 2;

    /** Les phases d'un match. */
    public enum Phase {
        /** Intro du round : combattants figés, chrono arrêté. */
        INTRO,
        /** Le round se joue. */
        COMBAT,
        /** Le round est fini ; pause avant le suivant. */
        FIN_ROUND,
        /** Le match est terminé : plus rien ne bouge. */
        FIN_MATCH
    }

    private final Participant j1;
    private final Participant j2;
    private final EtapeCollisions collisions;
    private final List<EcouteurMatch> ecouteurs = new ArrayList<>();
    private final List<ResultatRound> resultats = new ArrayList<>();

    private Phase phase = Phase.INTRO;
    private int ticksPhase = TICKS_INTRO;
    private int numeroRound = 1;
    private Chrono chrono = new Chrono(DUREE_ROUND_SECONDES);
    private int gel;
    private int ticksRound;
    private int pointsJ1;
    private int pointsJ2;
    private boolean roundDecisif;
    private int roundsDecisifsNuls;
    private Camp vainqueur;

    /**
     * Crée un match sans collisions (les coups ne touchent jamais). Pratique pour les tests.
     *
     * @param j1 le joueur 1
     * @param j2 le joueur 2
     */
    public Match(Participant j1, Participant j2) {
        this(j1, j2, EtapeCollisions.AUCUNE);
    }

    /**
     * Crée un match prêt à commencer le round 1.
     *
     * @param j1 le joueur 1
     * @param j2 le joueur 2
     * @param collisions l'étape 4 du tick, en général
     *     {@code () -> DetecteurCollisions.resoudre(j1, j2)}
     */
    public Match(Participant j1, Participant j2, EtapeCollisions collisions) {
        this.j1 = Objects.requireNonNull(j1, "j1");
        this.j2 = Objects.requireNonNull(j2, "j2");
        this.collisions = Objects.requireNonNull(collisions, "collisions");
        j1.nouveauRound();
        j2.nouveauRound();
    }

    /**
     * Abonne un écouteur aux événements du match.
     *
     * @param ecouteur l'écouteur (HUD, sons…)
     */
    public void ajouterEcouteur(EcouteurMatch ecouteur) {
        ecouteurs.add(Objects.requireNonNull(ecouteur, "ecouteur"));
    }

    /**
     * Gèle le jeu (hitstop) : les combattants et le chrono s'arrêtent, les touches sont encore lues.
     * Si un gel est déjà en cours, on garde le plus long.
     *
     * @param ticks durée du gel, en ticks
     */
    public void geler(int ticks) {
        gel = Math.max(gel, ticks);
    }

    /** Fait avancer le match d'un tick. Ne fait plus rien une fois le match terminé. */
    public void tick() {
        if (phase == Phase.FIN_MATCH) {
            return;
        }
        ticksRound++;                      // avant le gel : un tick gelé compte quand même
        j1.lireEntrees();
        j2.lireEntrees();
        if (gel > 0) {
            gel--;
            return;
        }
        switch (phase) {
            case INTRO -> tickIntro();
            case COMBAT -> tickCombat();
            case FIN_ROUND -> tickFinRound();
            default -> throw new IllegalStateException("Phase inattendue : " + phase);
        }
    }

    private void tickIntro() {
        if (ticksPhase == TICKS_INTRO) {
            ecouteurs.forEach(e -> e.debutRound(numeroRound));
        }
        ticksPhase--;
        if (ticksPhase == 0) {
            phase = Phase.COMBAT;
            ecouteurs.forEach(EcouteurMatch::debutCombat);
        }
    }

    private void tickCombat() {
        j1.tick();                         // 3. états
        j2.tick();
        geler(collisions.resoudre());      // 4. collisions : un coup qui touche gèle le jeu
        // 5. projectiles (#28) viendront ici.
        arbitrer();                        // 6. arbitre
    }

    private void tickFinRound() {
        ticksPhase--;
        if (ticksPhase == 0) {
            numeroRound++;
            chrono = new Chrono(DUREE_ROUND_SECONDES);
            ticksRound = 0;
            j1.nouveauRound();
            j2.nouveauRound();
            phase = Phase.INTRO;
            ticksPhase = TICKS_INTRO;
        }
    }

    /** Étape 6 : vérifie les règles de fin de round (GDD § 4), une fois que tout a bougé. */
    private void arbitrer() {
        chrono.tick();
        boolean koJ1 = j1.vie() <= 0;
        boolean koJ2 = j2.vie() <= 0;

        if (koJ1 && koJ2) {
            terminerRound(CauseFinRound.DOUBLE_KO, null);
        } else if (koJ1) {
            terminerRound(CauseFinRound.KO, Camp.J2);
        } else if (koJ2) {
            terminerRound(CauseFinRound.KO, Camp.J1);
        } else if (chrono.estFini()) {
            // Comparer vie1/max1 et vie2/max2 sans division : vie1 × max2 contre vie2 × max1.
            long pourcentJ1 = (long) j1.vie() * j2.vieMax();
            long pourcentJ2 = (long) j2.vie() * j1.vieMax();
            if (pourcentJ1 > pourcentJ2) {
                terminerRound(CauseFinRound.TEMPS_ECOULE, Camp.J1);
            } else if (pourcentJ2 > pourcentJ1) {
                terminerRound(CauseFinRound.TEMPS_ECOULE, Camp.J2);
            } else {
                terminerRound(CauseFinRound.EGALITE_AU_TEMPS, null);
            }
        }
    }

    private void terminerRound(CauseFinRound cause, Camp gagnant) {
        ResultatRound resultat = new ResultatRound(numeroRound, cause, gagnant);
        resultats.add(resultat);
        ecouteurs.forEach(e -> e.finRound(resultat));

        if (roundDecisif) {
            compterRoundDecisif(gagnant);
        } else {
            compterPoints(gagnant);
        }

        if (phase != Phase.FIN_MATCH) {
            phase = Phase.FIN_ROUND;
            ticksPhase = TICKS_FIN_ROUND;
        }
    }

    /** Round normal : +1 au gagnant, ou +1 chacun si le round est nul. */
    private void compterPoints(Camp gagnant) {
        if (gagnant != Camp.J2) {
            pointsJ1++;
        }
        if (gagnant != Camp.J1) {
            pointsJ2++;
        }
        boolean j1Arrive = pointsJ1 >= POINTS_POUR_GAGNER;
        boolean j2Arrive = pointsJ2 >= POINTS_POUR_GAGNER;
        if (j1Arrive && j2Arrive) {
            roundDecisif = true;
        } else if (j1Arrive) {
            terminerMatch(Camp.J1);
        } else if (j2Arrive) {
            terminerMatch(Camp.J2);
        }
    }

    /** Round décisif : le premier qui gagne un round gagne le match ; un nul ne donne pas de point. */
    private void compterRoundDecisif(Camp gagnant) {
        if (gagnant != null) {
            terminerMatch(gagnant);
            return;
        }
        roundsDecisifsNuls++;
        if (roundsDecisifsNuls >= ROUNDS_DECISIFS_NULS_MAX) {
            terminerMatch(null);
        }
    }

    private void terminerMatch(Camp gagnant) {
        vainqueur = gagnant;
        phase = Phase.FIN_MATCH;
        ecouteurs.forEach(e -> e.finMatch(gagnant));
    }

    /**
     * Phase en cours.
     *
     * @return la phase du match
     */
    public Phase phase() {
        return phase;
    }

    /**
     * Numéro du round en cours (ou du dernier joué si le match est fini).
     *
     * @return le numéro, à partir de 1
     */
    public int numeroRound() {
        return numeroRound;
    }

    /**
     * Secondes affichées par le chrono du round.
     *
     * @return les secondes restantes
     */
    public int secondesRestantes() {
        return chrono.secondesRestantes();
    }

    /**
     * Points marqués par un camp (rounds gagnés, plus les rounds nuls hors round décisif).
     *
     * @param camp le camp
     * @return ses points
     */
    public int points(Camp camp) {
        return camp == Camp.J1 ? pointsJ1 : pointsJ2;
    }

    /**
     * Indique si le prochain round (ou celui en cours) est un round décisif.
     *
     * @return vrai après un 2–2
     */
    public boolean estRoundDecisif() {
        return roundDecisif;
    }

    /**
     * Indique si le jeu est gelé (hitstop).
     *
     * @return vrai s'il reste des ticks de gel
     */
    public boolean estGele() {
        return gel > 0;
    }

    /**
     * Nombre de ticks joués depuis le début du round en cours, gel compris.
     * Repart à 0 au début de chaque round. Sert au mode debug (#18).
     *
     * @return les ticks joués dans ce round
     */
    public int ticksRound() {
        return ticksRound;
    }

    /**
     * Ticks de gel (hitstop) qu'il reste avant que le jeu reparte.
     *
     * @return 0 si le jeu n'est pas gelé
     */
    public int gelRestant() {
        return gel;
    }

    /**
     * Indique si le match est terminé.
     *
     * @return vrai une fois le vainqueur connu ou le match déclaré nul
     */
    public boolean estFini() {
        return phase == Phase.FIN_MATCH;
    }

    /**
     * Vainqueur du match.
     *
     * @return le camp gagnant, ou {@code null} si le match n'est pas fini ou s'il est nul
     */
    public Camp vainqueur() {
        return vainqueur;
    }

    /**
     * Indique si le match s'est terminé sur un nul.
     *
     * @return vrai si le match est fini sans vainqueur
     */
    public boolean estNul() {
        return estFini() && vainqueur == null;
    }

    /**
     * Résultats des rounds déjà joués, dans l'ordre.
     *
     * @return une liste en lecture seule
     */
    public List<ResultatRound> resultats() {
        return Collections.unmodifiableList(resultats);
    }

    /**
     * Le joueur 1 du match.
     *
     * @return le participant du camp J1
     */
    public Participant getParticipant1() {
        return j1;
    }

    /**
     * Le joueur 2 du match.
     *
     * @return le participant du camp J2
     */
    public Participant getParticipant2() {
        return j2;
    }
}
