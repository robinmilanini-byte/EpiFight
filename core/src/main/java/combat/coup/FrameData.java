// FrameData.java — issue #13
// Package : combat.coup
// Rôle : startup / active / recovery, hitstun, blockstun, hitstop
package combat.coup;

/**
 * Frame data d'un coup, en ticks (1 tick = 1/60 s).
 *
 * @param demarrage ticks avant que la hitbox apparaisse
 * @param actif ticks pendant lesquels la hitbox peut toucher
 * @param recuperation ticks après l'actif, pendant lesquels l'attaquant ne peut rien faire
 * @param hitstun ticks pendant lesquels l'adversaire touché ne peut pas agir
 * @param blockstun ticks pendant lesquels l'adversaire en garde ne peut pas agir
 * @param hitstop ticks de gel des deux combattants à l'impact
 */
public record FrameData(int demarrage, int actif, int recuperation, int hitstun, int blockstun, int hitstop) {

    /**
     * Durée totale du coup.
     *
     * @return démarrage + actif + récupération, en ticks
     */
    public int dureeTotale() {
        return demarrage + actif + recuperation;
    }

    /**
     * Indique si la hitbox peut toucher pendant ce tick du coup.
     *
     * @param tick numéro du tick depuis le début du coup, le premier étant le tick 1
     * @return vrai pendant l'actif
     */
    public boolean estActif(int tick) {
        return tick > demarrage && tick <= demarrage + actif;
    }
}
