package combat.inputs;

import java.util.List;

public class MoveMatcher {

    private final List<EntreeRelative> sequenceRequise;
    private final long delaiMaxFrames;

    public MoveMatcher(List<EntreeRelative> sequenceRequise, long delaiMaxFrames) {
        this.sequenceRequise = sequenceRequise;
        this.delaiMaxFrames = delaiMaxFrames;
    }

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

        if (entreePremiere == null || entreeDerniere == null) {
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