// Debout.java — issue #12
// Package : combat.combattant
// Rôle : état « debout » (au repos)
package combat.combattant;

/** Le combattant est debout, au repos. Pour l'instant, il le reste. */
public class Debout implements EtatCombattant {

    @Override
    public EtatCombattant tick(Combattant combattant) {
        return this;
    }
}
