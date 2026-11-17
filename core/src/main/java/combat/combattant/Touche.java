// Touche.java — issue #12
// Package : combat.combattant
// Rôle : état « touché » (hitstun après un coup reçu)
package combat.combattant;

/**
 * Le combattant vient d'être touché : il est en hitstun et ne peut pas agir.
 * S'il était en l'air, il retombe (sans vitesse horizontale) et attend d'être au sol.
 */
public class Touche implements EtatCombattant {

    private int ticksRestants;

    /**
     * Crée l'état touché.
     *
     * @param hitstun durée du hitstun, en ticks
     */
    public Touche(int hitstun) {
        this.ticksRestants = hitstun;
    }

    @Override
    public EtatCombattant tick(Combattant combattant) {
        boolean auSol = combattant.appliquerGravite();
        ticksRestants--;
        return ticksRestants <= 0 && auSol ? new Debout() : this;
    }

    @Override
    public Pose pose() {
        return Pose.TOUCHE;
    }
}
