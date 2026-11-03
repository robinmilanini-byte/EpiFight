package main.java.combat.inputs;

import java.util.LinkedList;
import java.util.List;

public class InputBuffer {
    private final LinkedList<EntreeTimestamp> buffer = new LinkedList<>();
    private final long fenetreMaxFrames;

    public InputBuffer(long fenetreMaxFrames) {
        this.fenetreMaxFrames = fenetreMaxFrames;
    }

    public void enregistrerAppui(EntreeJeu entree, long tempsActuel) {
        nettoyer(tempsActuel);
        buffer.add(new EntreeTimestamp(entree, tempsActuel));
    }

    public void nettoyer(long tempsActuel) {
        while (!buffer.isEmpty() && (tempsActuel - buffer.getFirst().getTemps() > fenetreMaxFrames)) {
            buffer.removeFirst();
        }
    }

    public List<EntreeTimestamp> getBuffer() {
        return buffer;
    }
    
    public void vider() {
        buffer.clear();
    }
}