// SourceEntrees.java — issue #12
// Package : combat.combattant
// Rôle : ce qui fournit les touches abstraites au combattant (clavier, manette, IA ou test)
package combat.combattant;

import combat.inputs.EntreeJeu;
import java.util.Set;

/** Fournit les touches appuyées à chaque tick (clavier, manette, IA ou test). */
public interface SourceEntrees {

    /**
     * Touches appuyées en ce moment.
     *
     * @return les touches appuyées (vide si aucune)
     */
    Set<EntreeJeu> touchesAppuyees();
}
