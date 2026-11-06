// Marche.java — issue #12
// Package : combat.combattant
// Rôle : état « marche » (avance ou recule)
package combat.combattant;

import combat.inputs.EntreeJeu;

/**
 * Le combattant marche : vers l'avant à {@link Physique#VITESSE_AVANT}, vers l'arrière à
 * {@link Physique#VITESSE_ARRIERE}. Avant et arrière dépendent du sens où il regarde.
 */
public class Marche extends EtatLibreAuSol {

    /** Crée l'état marche. */
    public Marche() {
        // Rien à préparer : l'état n'a pas de données.
    }

    @Override
    public EtatCombattant tick(Combattant combattant) {
        EtatCombattant action = attaqueOuSaut(combattant);
        if (action != null) {
            return action;
        }
        if (combattant.appuie(EntreeJeu.BAS)) {
            return new Accroupi();
        }
        int direction = combattant.directionRelative();
        if (direction == 0) {
            return new Debout();
        }
        float vitesse = direction > 0 ? Physique.VITESSE_AVANT : -Physique.VITESSE_ARRIERE;
        combattant.deplacer(combattant.versLeMonde(vitesse));
        return this;
    }
}
