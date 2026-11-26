// Debout.java — issue #12
// Package : combat.combattant
// Rôle : état « debout » (au repos)
package combat.combattant;


/** Le combattant est debout, au repos. */
public class Debout extends EtatLibreAuSol {

    /** Crée l'état debout. */
    public Debout() {
        // Rien à préparer : l'état n'a pas de données.
    }

    @Override
    public EtatCombattant tick(Combattant combattant) {
        EtatCombattant action = attaqueOuSaut(combattant);
        if (action != null) {
            return action;
        }
        EtatCombattant accroupiOuDash = accroupiOuDash(combattant);
        if (accroupiOuDash != null) {
            return accroupiOuDash;
        }
        if (combattant.directionRelative() != 0) {
            return new Marche();
        }
        return this;
    }

    @Override
    public Pose pose() {
        return Pose.DEBOUT;
    }
}
