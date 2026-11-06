// Debout.java — issue #12
// Package : combat.combattant
// Rôle : état « debout » (au repos)
package combat.combattant;

import combat.inputs.EntreeJeu;

/** Le combattant est debout, au repos. Il se met à marcher si DROITE ou GAUCHE est appuyée. */
public class Debout implements EtatCombattant {

    /** Crée l'état debout. */
    public Debout() {
        // Rien à préparer : l'état n'a pas encore de données.
    }

    @Override
    public EtatCombattant tick(Combattant combattant) {
        if (combattant.appuie(EntreeJeu.DROITE) || combattant.appuie(EntreeJeu.GAUCHE)) {
            return new Marche();
        }
        return this;
    }
}
