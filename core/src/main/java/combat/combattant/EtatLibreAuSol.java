// EtatLibreAuSol.java — issue #12
// Package : combat.combattant
// Rôle : ce qui est commun à Debout, Marche et Accroupi (le combattant est libre et au sol)
package combat.combattant;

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
        if (combattant.vientDAppuyer(EntreeJeu.POING_LEGER)) {
            return new Attaque(EntreeJeu.POING_LEGER, accroupi);
        }
        if (combattant.vientDAppuyer(EntreeJeu.PIED_LEGER)) {
            return new Attaque(EntreeJeu.PIED_LEGER, accroupi);
        }
        // (Ajouter si besoin les autres types de poings/pieds pour les rendre accessibles)
        if (combattant.appuie(EntreeJeu.HAUT)) {
            return Saut.depuis(combattant);
        }
        return null;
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
