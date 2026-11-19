/**
 * Le combattant et sa machine à états (patron État) : debout, marche, accroupi, saut,
 * attaque, garde, touché, K.O., victoire.
 *
 * <p>Chaque état décide, à chaque tick, de ce que fait le combattant et de l'état suivant.
 * Les statistiques d'un combattant sont lues depuis ses fichiers par la
 * {@link combat.combattant.FabriqueCombattant} (patron Fabrique). Positions en pixels du
 * monde, vitesses en pixels par tick.</p>
 */
package combat.combattant;
