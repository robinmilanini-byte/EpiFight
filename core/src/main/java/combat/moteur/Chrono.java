// Chrono.java — issue #11
// Package : combat.moteur
// Rôle : chronomètre d'un round, compté en ticks
package combat.moteur;

/** Chronomètre d'un round. Il compte en ticks (60 par seconde) et affiche des secondes. */
public class Chrono {

    /** Nombre de ticks dans une seconde. */
    public static final int TICKS_PAR_SECONDE = 60;

    private int ticksRestants;

    /**
     * Crée un chrono plein.
     *
     * @param secondes durée du round en secondes (99 dans le GDD)
     */
    public Chrono(int secondes) {
        this.ticksRestants = secondes * TICKS_PAR_SECONDE;
    }

    /**
     * Secondes affichées dans le HUD.
     *
     * @return les secondes restantes, arrondies au-dessus (59 ticks restants affichent encore 1)
     */
    public int secondesRestantes() {
        return (ticksRestants + TICKS_PAR_SECONDE - 1) / TICKS_PAR_SECONDE;
    }

    /** Fait avancer le chrono d'un tick. Il s'arrête à 0. */
    public void tick() {
        if (ticksRestants > 0) {
            ticksRestants--;
        }
    }

    /**
     * Indique si le temps est écoulé.
     *
     * @return vrai quand il ne reste plus aucun tick
     */
    public boolean estFini() {
        return ticksRestants == 0;
    }
}

