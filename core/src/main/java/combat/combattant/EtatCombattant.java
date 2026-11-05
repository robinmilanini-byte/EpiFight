// EtatCombattant.java — issue #12
// Package : combat.combattant
// Rôle : les états possibles (debout, saut, garde, attaque, hitstun, K.O....)
package combat.combattant;

/** Un état du combattant (patron État). */
public interface EtatCombattant {

    /**
     * Joue un tick dans cet état et choisit l'état suivant.
     *
     * @param combattant le combattant qui est dans cet état
     * @return l'état du tick suivant (lui-même s'il ne change pas)
     */
    EtatCombattant tick(Combattant combattant);
}
