package main.java.combat.inputs;

public class EntreeTimestamp {
    private final EntreeJeu entree;
    private final long temps;

    public EntreeTimestamp(EntreeJeu entree, long temps) {
        this.entree = entree;
        this.temps = temps;
    }

    public EntreeJeu getEntree() {
        return entree;
    }

    public long getTemps() {
        return temps;
    }
}