// ResultatRound.java — issue #11
// Package : combat.moteur
// Rôle : résultat d'un round terminé (numéro, cause, vainqueur)
package combat.moteur;

/**
 * Résultat d'un round terminé.
 *
 * @param numero numéro du round, à partir de 1
 * @param cause pourquoi le round s'est terminé
 * @param vainqueur le camp qui gagne le round, ou {@code null} si le round est nul
 */
public record ResultatRound(int numero, CauseFinRound cause, Camp vainqueur) {

    /**
     * Indique si le round est nul (double K.O. ou égalité au temps).
     *
     * @return vrai s'il n'y a pas de vainqueur
     */
    public boolean estNul() {
        return vainqueur == null;
    }
}
