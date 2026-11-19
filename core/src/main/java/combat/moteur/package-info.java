/**
 * Le déroulement d'un combat, sans graphismes : la boucle à pas fixe (60 ticks par seconde),
 * le {@link combat.moteur.Match} (rounds, chrono, gel, K.O., vainqueur) et ses écouteurs
 * (patron Observateur).
 *
 * <p>Tout se compte en ticks (1 tick = 1/60 s). Ordre fixe d'un tick : lire les touches,
 * gel (hitstop), états, collisions, arbitre. Ce package ne dépend pas de LibGDX : il se teste
 * sans fenêtre.</p>
 */
package combat.moteur;
