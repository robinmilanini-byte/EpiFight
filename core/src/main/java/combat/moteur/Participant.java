// Participant.java — issue #11
// Package : combat.moteur
// Rôle : ce que le Match attend d'un combattant (Combattant l'implémentera, #12)
package combat.moteur;

/**
 * Ce que le {@link Match} attend d'un combattant.
 *
 * <p>Le match ne connaît que cette interface : il peut donc être écrit et testé avant le
 * {@code Combattant} (#12), qui l'implémentera.</p>
 */
public interface Participant {

    /** Étape 1 du tick : lire les touches et remplir le tampon. Appelée aussi pendant le gel. */
    void lireEntrees();

    /** Étape 3 du tick : jouer un tick ; l'état du combattant décide de la suite. */
    void tick();

    /**
     * Vie actuelle.
     *
     * @return les points de vie restants (0 ou moins : K.O.)
     */
    int vie();

    /**
     * Vie au début d'un round.
     *
     * @return les points de vie maximum, strictement positifs
     */
    int vieMax();

    /** Prépare un nouveau round : vie au maximum, retour à la position de départ. */
    void nouveauRound();

    /**
     * Position horizontale : le milieu du corps.
     *
     * @return x en pixels du monde
     */
    float x();

    /**
     * Position verticale : les pieds (0 au sol).
     *
     * @return y en pixels du monde
     */
    float y();

    /**
     * Largeur du corps (la hurtbox).
     *
     * @return la largeur en pixels du monde
     */
    float largeurCorps();

    /**
     * Hauteur du corps, qui dépend de l'état (debout, accroupi, allongé).
     *
     * @return la hauteur en pixels du monde
     */
    float hauteurCorps();
}
