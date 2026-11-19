package combat.inputs;

/**
 * Traduit une touche absolue ({@link EntreeJeu}) en touche vue depuis le combattant
 * ({@link EntreeRelative}).
 */
public class InputTranslator {

    /** Classe utilitaire : on ne l'instancie pas. */
    private InputTranslator() {
    }

    /**
     * Traduit une touche selon le sens du regard. Gauche et droite deviennent avant ou
     * arrière ; les autres touches gardent leur nom.
     *
     * @param entree la touche appuyée
     * @param regardeVersDroite vrai si le combattant regarde vers la droite de l'écran
     * @return la touche relative
     * @throws IllegalArgumentException si la touche n'est pas gérée
     */
    public static EntreeRelative traduire(EntreeJeu entree, boolean regardeVersDroite) {
        switch (entree) {
            case GAUCHE:
                return regardeVersDroite ? EntreeRelative.ARRIERE : EntreeRelative.AVANT;
            case DROITE:
                return regardeVersDroite ? EntreeRelative.AVANT : EntreeRelative.ARRIERE;
            case HAUT:
                return EntreeRelative.HAUT;
            case BAS:
                return EntreeRelative.BAS;
            case POING_LEGER:
                return EntreeRelative.POING_LEGER;
            case POING_MOYEN:
                return EntreeRelative.POING_MOYEN;
            case POING_FORT:
                return EntreeRelative.POING_FORT;
            case PIED_LEGER:
                return EntreeRelative.PIED_LEGER;
            case PIED_MOYEN:
                return EntreeRelative.PIED_MOYEN;
            case PIED_FORT:
                return EntreeRelative.PIED_FORT;
            default:
                throw new IllegalArgumentException("Entrée non gérée : " + entree);
        }
    }
}
