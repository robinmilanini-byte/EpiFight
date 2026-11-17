// KO.java — issue #12
// Package : combat.combattant
// Rôle : état « K.O. » (vie à 0, jusqu'au round suivant)
package combat.combattant;

/** Le combattant est K.O. : il retombe s'il était en l'air et ne fait plus rien jusqu'au round suivant. */
public class KO implements EtatCombattant {

    /** Crée l'état K.O. */
    public KO() {
        // Rien à préparer : l'état n'a pas de données.
    }

    @Override
    public EtatCombattant tick(Combattant combattant) {
        combattant.appliquerGravite();
        return this;
    }

    @Override
    public float hauteurCorps() {
        return Physique.HAUTEUR_ALLONGE;
    }

    @Override
    public Pose pose() {
        return Pose.KO;
    }
}
