// EtatAttaque.java — issue #15
// Package : combat.combattant
// Rôle : ce qu'ont en commun les états qui jouent un coup (au sol et en l'air)
package combat.combattant;

import combat.coup.Coup;

/**
 * Un état où le combattant joue un coup : {@link Attaque} (au sol) et {@link AttaqueSautee}
 * (en l'air). Les collisions s'en servent pour savoir si la hitbox peut toucher.
 */
public interface EtatAttaque extends EtatCombattant {

    /**
     * Le coup joué.
     *
     * @return le coup (frame data, dégâts, recul, hauteur, hitbox)
     */
    Coup coup();

    /**
     * Numéro du tick en cours dans le coup.
     *
     * @return 1 au tick où le bouton est appuyé, puis +1 à chaque tick
     */
    int tickCourant();

    /**
     * Indique si le coup peut encore toucher : il est actif et n'a pas déjà touché.
     *
     * @return vrai si les collisions peuvent l'appliquer à ce tick
     */
    boolean peutToucher();

    /** Note que le coup a touché (ou a été bloqué) : il ne pourra plus toucher. */
    void marquerTouche();
}
