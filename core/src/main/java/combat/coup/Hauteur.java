// Hauteur.java — issue #13
// Package : combat.coup
// Rôle : hauteur d'un coup (haut, milieu, bas), pour la règle de garde
package combat.coup;

/** Hauteur d'un coup : elle décide quelle garde le bloque (GDD § 5.4). */
public enum Hauteur {
    /** Coup haut (les coups sautés) : bloqué debout, touche une garde accroupie. */
    HAUT,
    /** Coup au milieu : bloqué par les deux gardes. */
    MILIEU,
    /** Coup bas : bloqué accroupi, touche une garde debout. */
    BAS
}
