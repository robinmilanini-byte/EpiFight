// Marche.java — issues #12, #27
// Package : combat.combattant
// Rôle : état « marche » (avance ou recule, à la vitesse de ses statistiques)
package combat.combattant;

import combat.inputs.EntreeJeu;

/**
 * Le combattant marche : vers l'avant à la vitesse avant de ses {@link Statistiques}, vers
 * l'arrière à sa vitesse arrière. Chaque dieu a donc sa propre vitesse. Avant et arrière
 * dépendent du sens où il regarde.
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
        EtatCombattant dash = dash(combattant);
        if (dash != null) {
            return dash;
        }
        int direction = combattant.directionRelative();
        if (direction == 0) {
            return new Debout();
        }
        Statistiques stats = combattant.statistiques();
        float vitesse = direction > 0 ? stats.vitesseAvant() : -stats.vitesseArriere();
        combattant.deplacer(combattant.versLeMonde(vitesse));
        return this;
    }

    @Override
    public Pose pose() {
        return Pose.MARCHE;
    }
}
