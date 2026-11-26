package combat.inputs;

import java.util.List;

/**
 * Reconnaît une manipulation (une suite de touches relatives, comme avant, avant) dans le
 * {@link InputBuffer}.
 *
 * <p>Il remonte le tampon depuis l'appui le plus récent et cherche la suite à l'envers ;
 * d'autres touches peuvent s'intercaler. La manipulation compte si elle tient dans le délai.</p>
 */
public class MoveMatcher {

    private final List<EntreeRelative> sequenceRequise;
    private final long delaiMaxFrames;

    /**
     * Crée un détecteur de manipulation.
     *
     * @param sequenceRequise les touches à enchaîner, dans l'ordre
     * @param delaiMaxFrames écart maximum entre le premier et le dernier appui, en ticks
     */
    public MoveMatcher(List<EntreeRelative> sequenceRequise, long delaiMaxFrames) {
        this.sequenceRequise = sequenceRequise;
        this.delaiMaxFrames = delaiMaxFrames;
    }

    /**
     * Cherche la manipulation dans le tampon. Si elle est trouvée, le tampon est vidé.
     *
     * @param inputBuffer le tampon du joueur
     * @param regardeVersDroite sens du regard, pour traduire gauche / droite en avant / arrière
     * @param tempsActuel le tick courant
     * @return vrai si la suite est dans le tampon et tient dans le délai
     */
    public boolean verifier(InputBuffer inputBuffer, boolean regardeVersDroite, long tempsActuel) {
        List<EntreeTimestamp> buffer = inputBuffer.getBuffer();
        if (buffer.isEmpty()) return false;

        int indexSequence = sequenceRequise.size() - 1;
        
        EntreeTimestamp entreeDerniere = null;
        EntreeTimestamp entreePremiere = null;

        for (int i = buffer.size() - 1; i >= 0; i--) {
            EntreeTimestamp et = buffer.get(i);

            EntreeRelative relative = InputTranslator.traduire(et.getEntree(), regardeVersDroite);

            if (relative == sequenceRequise.get(indexSequence)) {
                
                if (indexSequence == sequenceRequise.size() - 1) {
                    entreeDerniere = et;
                }

                if (indexSequence == 0) {
                    entreePremiere = et;
                    break;
                }

                indexSequence--;
            }
        }

        // La dernière de la séquence est toujours trouvée avant la première : si la première
        // manque, c'est que la séquence n'y est pas
        if (entreePremiere == null) {
            return false;
        }

        long dureeTotale = entreeDerniere.getTemps() - entreePremiere.getTemps();

        if (dureeTotale <= delaiMaxFrames) {
            inputBuffer.vider();
            return true;
        }
        
        return false;
    }
}