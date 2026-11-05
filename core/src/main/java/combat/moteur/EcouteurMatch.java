// EcouteurMatch.java — issue #11
// Package : combat.moteur
// Rôle : écouteur des événements du match (patron Observateur : HUD, sons)
package combat.moteur;

/**
 * Écouteur des événements du match (patron Observateur).
 *
 * <p>Le HUD et les sons s'abonnent avec {@link Match#ajouterEcouteur(EcouteurMatch)}. Le match
 * les prévient sans savoir qui ils sont. Toutes les méthodes ont un corps vide par défaut :
 * chaque écouteur n'écrit que celles qui l'intéressent.</p>
 */
public interface EcouteurMatch {

    /**
     * Un round commence (« Round 1… »). Les combattants sont figés pendant l'intro.
     *
     * @param numero numéro du round, à partir de 1
     */
    default void debutRound(int numero) {
    }

    /** L'intro est finie (« Combattez ! ») : les combattants peuvent bouger. */
    default void debutCombat() {
    }

    /**
     * Un round vient de se terminer.
     *
     * @param resultat le résultat du round
     */
    default void finRound(ResultatRound resultat) {
    }

    /**
     * Le match est terminé.
     *
     * @param vainqueur le camp qui gagne le match, ou {@code null} si le match est nul
     */
    default void finMatch(Camp vainqueur) {
    }
}
