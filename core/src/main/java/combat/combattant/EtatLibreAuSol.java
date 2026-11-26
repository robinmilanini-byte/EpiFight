// EtatLibreAuSol.java — issue #12
// Package : combat.combattant
// Rôle : ce qui est commun à Debout, Marche et Accroupi (le combattant est libre et au sol)
package combat.combattant;

import combat.coup.CoupsNormaux;
import combat.inputs.EntreeJeu;

/**
 * Base des états où le combattant est au sol et libre : {@link Debout}, {@link Marche} et
 * {@link Accroupi}. Il peut attaquer, sauter, se garder et se retourner.
 */
public abstract class EtatLibreAuSol implements EtatCombattant {

    /** Crée l'état. */
    protected EtatLibreAuSol() {
        // Rien à préparer.
    }

    /**
     * Attaque ou saut, si une touche le demande. Ordre de priorité : bouton, puis haut.
     *
     * @param combattant le combattant
     * @return le nouvel état, ou {@code null} si aucune touche ne le demande
     */
    protected static EtatCombattant attaqueOuSaut(Combattant combattant) {
        boolean accroupi = combattant.appuie(EntreeJeu.BAS);
        for (EntreeJeu bouton : CoupsNormaux.BOUTONS) {
            if (combattant.vientDAppuyer(bouton)) {
                return new Attaque(combattant.coups().auSol(bouton, accroupi), accroupi);
            }
        }
        if (combattant.appuie(EntreeJeu.HAUT)) {
            return Saut.depuis(combattant);
        }
        return null;
    }

    /**
     * Dash, si un double appui vient d'être fait (#75). Seulement depuis {@link Debout} et
     * {@link Marche} : pas accroupi, pas en l'air.
     *
     * @param combattant le combattant
     * @return l'état dash, ou {@code null} s'il n'y a pas de double appui
     */
    protected static EtatCombattant dash(Combattant combattant) {
        int sens = combattant.dashDemande();
        return sens != 0 ? new Dash(sens) : null;
    }

    /**
     * Ce que debout et marche regardent avant de se déplacer : s'accroupir (bas) ou
     * dasher (double appui). Pas en l'air.
     *
     * @param combattant le combattant
     * @return l'état demandé, ou {@code null}
     */
    protected static EtatCombattant accroupiOuDash(Combattant combattant) {
        if (combattant.appuie(EntreeJeu.BAS)) {
            return new Accroupi();
        }
        return dash(combattant);
    }

    @Override
    public boolean peutSeGarder() {
        return true;
    }

    @Override
    public boolean peutSeRetourner() {
        return true;
    }
}
