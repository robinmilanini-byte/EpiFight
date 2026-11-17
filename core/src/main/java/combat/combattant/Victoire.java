// Victoire.java — issue #12
// Package : combat.combattant
// Rôle : état « victoire » (pose du gagnant à la fin du match)
package combat.combattant;

/** Le combattant a gagné le match : il prend la pose et ne fait plus rien. */
public class Victoire implements EtatCombattant {

    /** Crée l'état victoire. */
    public Victoire() {
        // Rien à préparer : l'état n'a pas de données.
    }

    @Override
    public EtatCombattant tick(Combattant combattant) {
        combattant.appliquerGravite();
        return this;
    }

    @Override
    public Pose pose() {
        return Pose.VICTOIRE;
    }
}
