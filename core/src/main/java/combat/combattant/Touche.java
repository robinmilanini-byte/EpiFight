// Touche.java — issues #12, #21
// Package : combat.combattant
// Rôle : état « touché » (hitstun après un coup reçu), éventuellement à terre
package combat.combattant;

/**
 * Le combattant vient d'être touché : il est en hitstun et ne peut pas agir.
 * S'il était en l'air, il retombe (sans vitesse horizontale) et attend d'être au sol.
 *
 * <p>Un coup qui fait tomber (le spécial) le met <em>à terre</em> : il est alors invulnérable
 * jusqu'à ce qu'il se relève, comme dans Street Fighter.</p>
 */
public class Touche implements EtatCombattant {

    private final boolean aTerre;
    private int ticksRestants;

    /**
     * Crée l'état touché, debout.
     *
     * @param hitstun durée du hitstun, en ticks
     */
    public Touche(int hitstun) {
        this(hitstun, false);
    }

    /**
     * Crée l'état touché.
     *
     * @param hitstun durée du hitstun, en ticks
     * @param aTerre vrai si le coup l'a fait tomber : il est invulnérable jusqu'à la fin
     */
    public Touche(int hitstun, boolean aTerre) {
        this.ticksRestants = hitstun;
        this.aTerre = aTerre;
    }

    @Override
    public EtatCombattant tick(Combattant combattant) {
        boolean auSol = combattant.appliquerGravite();
        ticksRestants--;
        return ticksRestants <= 0 && auSol ? new Debout() : this;
    }

    /**
     * Indique s'il est à terre (pour la vue et les tests).
     *
     * @return vrai si le coup l'a fait tomber
     */
    public boolean estATerre() {
        return aTerre;
    }

    @Override
    public boolean estInvulnerable() {
        return aTerre;
    }

    @Override
    public Pose pose() {
        return Pose.TOUCHE;
    }
}
