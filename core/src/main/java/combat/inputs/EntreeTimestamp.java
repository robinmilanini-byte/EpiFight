package combat.inputs;

/**
 * Un appui de touche daté : quelle touche, et à quel tick. C'est une case du
 * {@link InputBuffer}.
 */
public class EntreeTimestamp {
    private final EntreeJeu entree;
    private final long temps;

    /**
     * Crée un appui daté.
     *
     * @param entree la touche appuyée
     * @param temps le tick de l'appui
     */
    public EntreeTimestamp(EntreeJeu entree, long temps) {
        this.entree = entree;
        this.temps = temps;
    }

    /**
     * La touche appuyée.
     *
     * @return la touche, absolue (gauche / droite de l'écran)
     */
    public EntreeJeu getEntree() {
        return entree;
    }

    /**
     * Le moment de l'appui.
     *
     * @return le numéro du tick
     */
    public long getTemps() {
        return temps;
    }
}
