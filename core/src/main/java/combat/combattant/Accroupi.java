// Accroupi.java — issue #12
// Package : combat.combattant
// Rôle : état « accroupi » (bas tenu)
package combat.combattant;

import combat.inputs.EntreeJeu;

/** Le combattant est accroupi tant que bas est tenu. Il ne se déplace pas. */
public class Accroupi extends EtatLibreAuSol {

    /** Crée l'état accroupi. */
    public Accroupi() {
        // Rien à préparer : l'état n'a pas de données.
    }

    @Override
    public EtatCombattant tick(Combattant combattant) {
        EtatCombattant action = attaqueOuSaut(combattant);
        if (action != null) {
            return action;
        }
        if (combattant.appuie(EntreeJeu.BAS)) {
            return this;
        }
        return combattant.directionRelative() != 0 ? new Marche() : new Debout();
    }

    @Override
    public boolean estAccroupi() {
        return true;
    }

    @Override
    public Pose pose() {
        return Pose.ACCROUPI;
    }
}
