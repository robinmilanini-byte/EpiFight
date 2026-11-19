package combat.inputs;

/**
 * Une touche vue depuis le combattant : les directions horizontales deviennent
 * « avant » (vers l'adversaire) ou « arrière » (s'en éloigner, donc se garder).
 *
 * <p>Obtenue avec {@link InputTranslator#traduire(EntreeJeu, boolean)}. Les manipulations
 * spéciales ({@link MoveMatcher}) s'écrivent avec ces touches, pour marcher des deux côtés
 * de l'écran.</p>
 */
public enum EntreeRelative {
    /** Direction haut. */
    HAUT,
    /** Direction bas. */
    BAS,
    /** Gauche de l'écran, sans tenir compte du sens du regard. */
    GAUCHE,
    /** Droite de l'écran, sans tenir compte du sens du regard. */
    DROITE,
    /** Vers l'adversaire. */
    AVANT,
    /** À l'opposé de l'adversaire : recule, et garde si un coup arrive. */
    ARRIERE,
    /** Poing léger (LP). */
    POING_LEGER,
    /** Poing moyen (MP). */
    POING_MOYEN,
    /** Poing fort (HP). */
    POING_FORT,
    /** Pied léger (LK). */
    PIED_LEGER,
    /** Pied moyen (MK). */
    PIED_MOYEN,
    /** Pied fort (HK). */
    PIED_FORT
}
