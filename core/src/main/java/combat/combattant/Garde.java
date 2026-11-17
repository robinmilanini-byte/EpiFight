// Garde.java — issue #12
// Package : combat.combattant
// Rôle : état « garde » (blockstun après un coup bloqué)
package combat.combattant;

import combat.inputs.EntreeJeu;

/**
 * Le combattant vient de bloquer un coup : il est en blockstun et ne peut pas agir.
 * Il peut continuer à bloquer les coups suivants (GDD § 5.4).
 *
 * <p>Debout ou accroupie : la règle des hauteurs (haut, milieu, bas) viendra avec #13.</p>
 */
public class Garde implements EtatCombattant {

    private final boolean accroupie;
    private int ticksRestants;

    /**
     * Crée la garde.
     *
     * @param blockstun durée du blockstun, en ticks
     * @param accroupie vrai pour une garde accroupie (bas-arrière)
     */
    public Garde(int blockstun, boolean accroupie) {
        this.ticksRestants = blockstun;
        this.accroupie = accroupie;
    }

    @Override
    public EtatCombattant tick(Combattant combattant) {
        ticksRestants--;
        if (ticksRestants > 0) {
            return this;
        }
        return accroupie && combattant.appuie(EntreeJeu.BAS) ? new Accroupi() : new Debout();
    }

    @Override
    public boolean peutSeGarder() {
        return true;
    }

    @Override
    public boolean estAccroupi() {
        return accroupie;
    }

    @Override
    public Pose pose() {
        return Pose.GARDE;
    }
}
