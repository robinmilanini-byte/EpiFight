// FrontMontant.java — issue #37
// Package : combat.vue.ecrans
// Rôle : repère le moment où un bouton vient d'être appuyé (il ne l'était pas à l'image d'avant)
package combat.vue.ecrans;

/**
 * Repère un appui : vrai seulement à l'image où le bouton passe de relâché à appuyé.
 *
 * <p>À la première image, on ne signale rien : un bouton déjà tenu en arrivant sur un écran
 * (par exemple A, encore enfoncé après avoir validé l'écran d'avant) ne déclenche pas d'action.</p>
 */
final class FrontMontant {

    private boolean avant;
    private boolean premiereImage = true;

    /**
     * Donne l'état du bouton pour cette image.
     *
     * @param appuye vrai si le bouton est enfoncé maintenant
     * @return vrai s'il vient d'être appuyé (relâché à l'image d'avant)
     */
    boolean mettreAJour(boolean appuye) {
        boolean front = !premiereImage && appuye && !avant;
        avant = appuye;
        premiereImage = false;
        return front;
    }
}
