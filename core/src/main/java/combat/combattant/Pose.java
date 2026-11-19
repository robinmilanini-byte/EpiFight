// Pose.java — refactor : poses des états
// Package : combat.combattant
// Rôle : la pose d'un état, pour que la vue n'ait plus à tester les classes d'états
package combat.combattant;

/**
 * La pose d'un combattant, telle que la vue et les sons la voient. Chaque
 * {@link EtatCombattant} dit lui-même quelle pose il représente
 * ({@link EtatCombattant#pose()}), ce qui évite de tester les classes d'états avec
 * {@code instanceof} en dehors du modèle.
 *
 * <p>Ajouter une pose ici fait échouer la compilation de tout {@code switch} qui retourne une
 * valeur sur une pose : on est obligé de traiter le nouveau cas.</p>
 */
public enum Pose {
    /** Debout, au repos. */
    DEBOUT,
    /** Marche (avant ou arrière). */
    MARCHE,
    /** Dash (avant ou arrière). L'état est alors un {@link Dash}. */
    DASH,
    /** Accroupi. */
    ACCROUPI,
    /** En l'air, sans coup. */
    SAUT,
    /** Un coup en cours, au sol ou en l'air. L'état est alors un {@link EtatAttaque}. */
    ATTAQUE,
    /** Blockstun après un coup bloqué. */
    GARDE,
    /** Hitstun après un coup reçu. */
    TOUCHE,
    /** K.O. */
    KO,
    /** Pose du gagnant à la fin du match. */
    VICTOIRE
}
