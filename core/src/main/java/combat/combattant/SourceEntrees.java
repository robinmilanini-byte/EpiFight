// SourceEntrees.java — issues #12, #47
// Package : combat.combattant
// Rôle : ce qui fournit les touches abstraites au combattant (clavier, manette, IA ou test)
package combat.combattant;

import combat.inputs.EntreeJeu;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** Fournit les touches appuyées à chaque tick (clavier, manette, IA ou test). */
public interface SourceEntrees {

    /**
     * Touches appuyées en ce moment.
     *
     * @return les touches appuyées (vide si aucune)
     */
    Set<EntreeJeu> touchesAppuyees();

    /**
     * Réunit plusieurs sources en une seule : une touche est appuyée si elle l'est sur au moins
     * une des sources. Un joueur peut ainsi jouer au clavier et à la manette en même temps (#47).
     *
     * @param sources les sources à réunir (par exemple le clavier et la manette d'un joueur)
     * @return une source qui renvoie la réunion des touches de toutes les sources
     */
    static SourceEntrees reunion(SourceEntrees... sources) {
        List<SourceEntrees> liste = List.of(sources);
        return () -> {
            Set<EntreeJeu> touches = EnumSet.noneOf(EntreeJeu.class);
            for (SourceEntrees source : liste) {
                touches.addAll(source.touchesAppuyees());
            }
            return touches;
        };
    }
}
