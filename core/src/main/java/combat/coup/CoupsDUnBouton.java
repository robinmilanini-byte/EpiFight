// CoupsDUnBouton.java — issue #13
// Package : combat.coup
// Rôle : les 3 coups d'un bouton d'attaque : debout, accroupi, sauté
package combat.coup;

/**
 * Les 3 coups d'un bouton d'attaque (par exemple poing léger), selon la posture.
 *
 * @param debout le coup debout
 * @param accroupi le coup accroupi (bas + bouton)
 * @param saute le coup en l'air
 */
public record CoupsDUnBouton(Coup debout, Coup accroupi, Coup saute) {
}
