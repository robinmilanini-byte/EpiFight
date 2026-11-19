// EtatCombattant.java — issue #12
// Package : combat.combattant
// Rôle : les états possibles (debout, saut, garde, attaque, hitstun, K.O....)
package combat.combattant;

/**
 * Un état du combattant (patron État).
 *
 * <p>Chaque état décide, à chaque tick, de ce que fait le combattant et de l'état suivant.
 * Il dit aussi ce que le combattant a le droit de faire (se garder, se retourner) et la taille
 * de sa boîte de corps.</p>
 */
public interface EtatCombattant {

    /**
     * La pose que représente cet état (pour la vue et les sons). Chaque état doit la donner :
     * il n'y a pas de valeur par défaut, pour qu'un nouvel état ne puisse pas l'oublier.
     *
     * @return la pose
     */
    Pose pose();

    /**
     * Joue un tick dans cet état et choisit l'état suivant.
     *
     * @param combattant le combattant qui est dans cet état
     * @return l'état du tick suivant (lui-même s'il ne change pas)
     */
    EtatCombattant tick(Combattant combattant);

    /**
     * Indique si le combattant peut se mettre en garde dans cet état (GDD § 5.4).
     *
     * @return vrai s'il est au sol et libre (ni en coup, ni en hitstun)
     */
    default boolean peutSeGarder() {
        return false;
    }

    /**
     * Indique si le combattant peut se retourner vers l'adversaire (GDD § 5.2).
     *
     * @return vrai s'il est au sol, hors coup et hors hitstun
     */
    default boolean peutSeRetourner() {
        return false;
    }

    /**
     * Indique si le combattant est accroupi dans cet état.
     *
     * @return vrai s'il est accroupi
     */
    default boolean estAccroupi() {
        return false;
    }

    /**
     * Indique si le combattant ne peut pas être touché dans cet état (à terre après un coup
     * qui fait tomber : on ne frappe pas un adversaire au sol).
     *
     * @return vrai s'il est invulnérable
     */
    default boolean estInvulnerable() {
        return false;
    }

    /**
     * Hauteur de la boîte de corps dans cet état, en pixels du monde.
     *
     * @return la hauteur (accroupi ou debout par défaut)
     */
    default float hauteurCorps() {
        return estAccroupi() ? Physique.HAUTEUR_ACCROUPI : Physique.HAUTEUR_DEBOUT;
    }
}
