package combat.inputs;

public class InputTranslator {
 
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