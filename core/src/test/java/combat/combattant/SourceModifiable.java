// SourceModifiable.java — issue #12
// Package : combat.combattant
// Rôle : outil de test : une source de touches qu'on appuie et relâche à la main
package combat.combattant;

import combat.inputs.EntreeJeu;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** Une source de touches pour les tests : on appuie et on relâche à la main, comme un joueur. */
final class SourceModifiable implements SourceEntrees {

    private final EnumSet<EntreeJeu> tenues = EnumSet.noneOf(EntreeJeu.class);

    /** Tient ces touches (en plus de celles déjà tenues). */
    void appuyer(EntreeJeu... touches) {
        tenues.addAll(List.of(touches));
    }

    /** Relâche ces touches. */
    void relacher(EntreeJeu... touches) {
        List.of(touches).forEach(tenues::remove);
    }

    /** Relâche tout. */
    void toutRelacher() {
        tenues.clear();
    }

    @Override
    public Set<EntreeJeu> touchesAppuyees() {
        return EnumSet.copyOf(tenues);
    }

    /** Joue des ticks complets, dans l'ordre du moteur : lire les touches, puis l'état réagit. */
    static void jouerTicks(Combattant combattant, int nombre) {
        for (int i = 0; i < nombre; i++) {
            combattant.lireEntrees();
            combattant.tick();
        }
    }
}
