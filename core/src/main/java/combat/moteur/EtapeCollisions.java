// EtapeCollisions.java — issue #15
// Package : combat.moteur
// Rôle : l'étape 4 du tick (collisions), fournie au Match sans qu'il connaisse les combattants
package combat.moteur;

/**
 * L'étape des collisions (étape 4 du tick, GDD § 5.1), donnée au {@link Match} de l'extérieur.
 *
 * <p>Le match ne connaît que des {@link Participant} : il ne sait pas ce qu'est une hitbox.
 * Celui qui crée le match lui donne donc cette étape, en général
 * {@code () -> DetecteurCollisions.resoudre(j1, j2)}. En test, une fausse étape suffit.
 * Même idée que le {@code Runnable} de la {@link BouclePasFixe}.</p>
 */
@FunctionalInterface
public interface EtapeCollisions {

    /** Une étape qui ne fait rien : pas de collisions, jamais de gel. */
    EtapeCollisions AUCUNE = () -> 0;

    /**
     * Applique les collisions du tick (coups qui touchent, corps qui se repoussent…).
     *
     * @return le nombre de ticks de gel (hitstop) à appliquer, 0 si aucun coup ne touche
     */
    int resoudre();
}
