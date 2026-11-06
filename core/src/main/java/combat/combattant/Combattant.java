// Combattant.java — issue #12
// Package : combat.combattant
// Rôle : un combattant : position, vie, état courant, coups
package combat.combattant;

import combat.inputs.EntreeJeu;
import combat.moteur.Participant;
import java.util.EnumSet;
import java.util.Set;

/** Un combattant piloté par son état courant (patron État). */
public class Combattant implements Participant {

    private final int vieMax;
    private final SourceEntrees source;
    private Set<EntreeJeu> touches = EnumSet.noneOf(EntreeJeu.class);
    private int vie;
    private float x;
    private EtatCombattant etat;

    /**
     * Crée un combattant debout, avec toute sa vie.
     *
     * @param vieMax vie maximale du combattant
     * @param source d'où viennent les touches appuyées (clavier, manette, IA ou test)
     */
    public Combattant(int vieMax, SourceEntrees source) {
        this.vieMax = vieMax;
        this.source = source;
        nouveauRound();
    }

    @Override
    public void lireEntrees() {
        touches = source.touchesAppuyees();
    }

    /**
     * Indique si une touche est appuyée pendant ce tick.
     *
     * @param touche la touche abstraite
     * @return vrai si elle est appuyée
     */
    public boolean appuie(EntreeJeu touche) {
        return touches.contains(touche);
    }

    @Override
    public void tick() {
        etat = etat.tick(this);
    }

    @Override
    public void nouveauRound() {
        vie = vieMax;
        x = 0; // position de départ : réglée plus tard avec l'arène (étape 5)
        etat = new Debout();
    }

    /**
     * Déplace le combattant à l'horizontale.
     *
     * @param dx déplacement en pixels du monde (positif : vers la droite)
     */
    public void deplacer(float dx) {
        x += dx;
    }

    /**
     * Position horizontale.
     *
     * @return x en pixels du monde
     */
    public float x() {
        return x;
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
