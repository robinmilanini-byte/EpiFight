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
            case POING:
                return EntreeRelative.POING;
            case PIED:
                return EntreeRelative.PIED;
            default:
                throw new IllegalArgumentException("Entrée non gérée : " + entree);
        }
    }
}