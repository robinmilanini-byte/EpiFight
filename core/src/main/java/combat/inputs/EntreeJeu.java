package combat.inputs;

/**
 * Une touche abstraite, telle que le joueur l'appuie (absolue : gauche reste gauche).
 *
 * <p>Le modèle ne connaît que ces touches : le clavier, une manette ou un script de test
 * fournissent les mêmes. Pour savoir si une direction veut dire « avant » ou « arrière »,
 * on la traduit avec {@link InputTranslator}.</p>
 */
public enum EntreeJeu {
    /** Direction haut : sauter. */
    HAUT,
    /** Direction bas : s'accroupir. */
    BAS,
    /** Direction gauche de l'écran. */
    GAUCHE,
    /** Direction droite de l'écran. */
    DROITE,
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
