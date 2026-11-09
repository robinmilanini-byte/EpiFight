// Attaque.java — issue #12
// Package : combat.combattant
// Rôle : état « attaque » au sol (debout ou accroupi), le temps du coup
package combat.combattant;

import combat.inputs.EntreeJeu;

/**
 * Le combattant donne un coup au sol. Il ne peut rien faire d'autre jusqu'à la fin de la
 * récupération.
 *
 * <p>Les durées viennent de la frame data de référence de Poséidon (GDD § 5.3) :
 * démarrage + actif + récupération. Elles sont <em>provisoires</em> : avec #13, l'attaque
 * recevra un {@code Coup} (une donnée) au lieu d'un bouton.</p>
 */
public class Attaque implements EtatCombattant {

    /** Poing debout : 4 + 3 + 8 ticks. */
    public static final int DUREE_POING = 15;
    /** Pied debout : 8 + 4 + 16 ticks. */
    public static final int DUREE_PIED = 28;
    /** Poing accroupi : 5 + 3 + 9 ticks. */
    public static final int DUREE_POING_ACCROUPI = 17;
    /** Pied accroupi : 9 + 4 + 20 ticks. */
    public static final int DUREE_PIED_ACCROUPI = 33;

    private final EntreeJeu bouton;
    private final boolean accroupie;
    private int ticksRestants;

    /**
     * Crée l'attaque.
     *
     * @param bouton le bouton du coup ({@link EntreeJeu#POING} ou {@link EntreeJeu#PIED})
     * @param accroupie vrai pour un coup accroupi
     */
    public Attaque(EntreeJeu bouton, boolean accroupie) {
        this.bouton = bouton;
        this.accroupie = accroupie;
        this.ticksRestants = dureeDe(bouton, accroupie);
    }

    /**
     * Durée totale d'un coup au sol.
     *
     * @param bouton poing ou pied
     * @param accroupie vrai pour un coup accroupi
     * @return démarrage + actif + récupération, en ticks
     */
    public static int dureeDe(EntreeJeu bouton, boolean accroupie) {
        switch (bouton) {
            case POING_LEGER:
            case POING_MOYEN:
            case POING_FORT:
                return accroupie ? DUREE_POING_ACCROUPI : DUREE_POING;
            case PIED_LEGER:
            case PIED_MOYEN:
            case PIED_FORT:
                return accroupie ? DUREE_PIED_ACCROUPI : DUREE_PIED;
            default:
                return DUREE_POING;
        }
    }

    @Override
    public EtatCombattant tick(Combattant combattant) {
        ticksRestants--;
        if (ticksRestants > 0) {
            return this;
        }
        return accroupie && combattant.appuie(EntreeJeu.BAS) ? new Accroupi() : new Debout();
    }

    /**
     * Le bouton du coup (pour la vue et pour #13).
     *
     * @return poing ou pied
     */
    public EntreeJeu bouton() {
        return bouton;
    }

    @Override
    public boolean estAccroupi() {
        return accroupie;
    }
}
