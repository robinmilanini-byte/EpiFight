// NavigationEcrans.java — issue #37
// Package : combat.vue.ecrans
// Rôle : ce qu'un écran peut demander au jeu : aller au titre, lancer un combat, montrer la victoire
package combat.vue.ecrans;

/**
 * Les changements d'écran qu'un écran peut demander. {@code JeuCombat} l'implémente : les
 * écrans ne se connaissent pas entre eux, ils passent par lui.
 *
 * <p>Le changement se fait au début de l'image suivante : l'écran qui le demande finit son
 * image tranquillement, puis il est libéré.</p>
 */
public interface NavigationEcrans {

    /** Affiche l'écran titre. */
    void allerAuTitre();

    /** Lance un nouveau combat (Poséidon contre Zeus), depuis le premier round. */
    void lancerCombat();

    /**
     * Affiche l'écran de victoire.
     *
     * @param nomGagnant le nom du gagnant (par exemple « Zeus »), ou {@code null} pour un match nul
     * @param dossierGagnant son dossier dans {@code assets/combattants/}, ou {@code null} pour un match nul
     */
    void afficherVictoire(String nomGagnant, String dossierGagnant);
}
