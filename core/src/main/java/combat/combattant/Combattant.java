// Combattant.java — issue #12
// Package : combat.combattant
// Rôle : un combattant : position, vie, état courant, coups
package combat.combattant;

import combat.moteur.Participant;

/** Un combattant piloté par son état courant (patron État). */
public class Combattant implements Participant {

    private final int vieMax;
    private int vie;
    private EtatCombattant etat;

    /**
     * Crée un combattant debout, avec toute sa vie.
     *
     * @param vieMax vie maximale du combattant
     */
    public Combattant(int vieMax) {
        this.vieMax = vieMax;
        nouveauRound();
    }

    @Override
    public void lireEntrees() {
        // Les touches (clavier, manette ou IA) seront lues ici à une prochaine étape.
    }

    @Override
    public void tick() {
        etat = etat.tick(this);
    }

    @Override
    public void nouveauRound() {
        vie = vieMax;
        etat = new Debout();
    }

    /**
     * Retire des points de vie au combattant.
     *
     * @param degats points de vie perdus
     */
    public void subirDegats(int degats) {
        vie -= degats;
    }

    @Override
    public int vie() {
        return vie;
    }

    @Override
    public int vieMax() {
        return vieMax;
    }

    /**
     * État courant (pour les tests et la vue).
     *
     * @return l'état du combattant
     */
    public EtatCombattant etat() {
        return etat;
    }
}
