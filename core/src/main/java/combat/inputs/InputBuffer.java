package combat.inputs;

import java.util.LinkedList;
import java.util.List;

/**
 * Le tampon d'entrées : les derniers appuis d'un joueur, du plus ancien au plus récent.
 *
 * <p>Il ne garde que les appuis récents (une fenêtre de quelques ticks) : c'est là que
 * {@link MoveMatcher} cherche les manipulations comme avant, avant.</p>
 */
public class InputBuffer {
    private final LinkedList<EntreeTimestamp> buffer = new LinkedList<>();
    private final long fenetreMaxFrames;

    /**
     * Crée un tampon vide.
     *
     * @param fenetreMaxFrames âge maximum d'un appui gardé, en ticks
     */
    public InputBuffer(long fenetreMaxFrames) {
        this.fenetreMaxFrames = fenetreMaxFrames;
    }

    /**
     * Ajoute un appui à la fin du tampon, après avoir retiré les appuis trop vieux.
     *
     * @param entree la touche appuyée
     * @param tempsActuel le tick courant
     */
    public void enregistrerAppui(EntreeJeu entree, long tempsActuel) {
        nettoyer(tempsActuel);
        buffer.add(new EntreeTimestamp(entree, tempsActuel));
    }

    /**
     * Retire du début du tampon les appuis plus vieux que la fenêtre.
     *
     * @param tempsActuel le tick courant
     */
    public void nettoyer(long tempsActuel) {
        while (!buffer.isEmpty() && (tempsActuel - buffer.getFirst().getTemps() > fenetreMaxFrames)) {
            buffer.removeFirst();
        }
    }

    /**
     * Les appuis gardés.
     *
     * @return la liste, du plus ancien au plus récent (la liste du tampon elle-même)
     */
    public List<EntreeTimestamp> getBuffer() {
        return buffer;
    }

    /** Vide le tampon, par exemple après une manipulation reconnue, pour ne pas la rejouer. */
    public void vider() {
        buffer.clear();
    }
}
