// CauseFinRound.java — issue #11
// Package : combat.moteur
// Rôle : pourquoi un round s'est terminé (GDD § 4)
package combat.moteur;

/** Pourquoi un round s'est terminé (GDD § 4, « Fin d'un round »). */
public enum CauseFinRound {
    /** Un seul combattant a une vie à 0 ou moins : l'autre gagne. */
    KO,
    /** Les deux tombent au même tick : round nul. */
    DOUBLE_KO,
    /** Chrono à 0 : le plus haut pourcentage de vie gagne. */
    TEMPS_ECOULE,
    /** Chrono à 0 avec des pourcentages égaux : round nul. */
    EGALITE_AU_TEMPS
}
