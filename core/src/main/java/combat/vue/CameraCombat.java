// CameraCombat.java — issues #17, #83
// Package : combat.vue
// Rôle : effets de caméra : parallaxe du décor et tremblement de l'écran sur les coups
package combat.vue;

import com.badlogic.gdx.math.MathUtils;

/**
 * Les effets de la caméra de combat, purement visuels (le modèle n'en sait rien) :
 * <ul>
 *   <li><b>parallaxe</b> : le décor glisse moins vite que les combattants, ce qui donne de la
 *       profondeur quand la caméra suit le combat ;</li>
 *   <li><b>tremblement</b> : l'écran tremble quelques instants sur les coups moyens, forts et le
 *       spécial. Il décroît jusqu'à zéro.</li>
 * </ul>
 * <p>Le temps est celui de l'affichage (secondes), pas les ticks du modèle : le tremblement
 * continue donc pendant le gel (hitstop), ce qui renforce l'impact.</p>
 */
public class CameraCombat {

    /** Le décor glisse à cette part de la vitesse de la caméra (0 : fixe à l'écran, 1 : comme les combattants). */
    public static final float FACTEUR_PARALLAXE = 0.5f;
    /**
     * Zoom de la caméra du combat : 0,7 montre 70 % de la largeur et de la hauteur habituelles,
     * donc tout ce qui est dans l'arène (combattants, décor) paraît 1,43 fois plus grand.
     * Le modèle ne change pas ; l'écart maximal (Physique.ECART_MAX) garde les deux à l'écran.
     */
    public static final float ZOOM = 0.7f;
    /** Bas de la vue, en y du monde : 0 = les pieds au bas de l'écran. Négatif : on voit un peu de sol. */
    public static final float BAS_VUE = -20f;

    /** Tremblement d'un coup moyen. */
    public static final float AMPLITUDE_MOYEN = 4f;
    /** Tremblement d'un coup fort ou d'un K.O. */
    public static final float AMPLITUDE_FORT = 8f;
    /** Tremblement du spécial. */
    public static final float AMPLITUDE_SPECIAL = 12f;
    /** Durée d'un tremblement, en secondes. */
    public static final float DUREE_TREMBLEMENT = 0.25f;

    private float amplitude;
    private float tempsRestant;
    private float decalageX;
    private float decalageY;

    /**
     * Crée les effets de caméra, au repos (pas de tremblement, pas de décalage). Rien à préparer.
     */
    public CameraCombat() {
    }

    /**
     * Décalage du décor par rapport au bord gauche de l'écran : quand la caméra va vers la droite,
     * le décor recule moins que les combattants.
     *
     * @param cameraX position x de la caméra
     * @param centre position x de la caméra quand elle est au milieu de sa course
     * @param facteur part de la vitesse de la caméra (0 à 1)
     * @return de combien décaler le décor, en pixels du monde (négatif : vers la gauche)
     */
    public static float decalageParallaxe(float cameraX, float centre, float facteur) {
        return -(cameraX - centre) * facteur;
    }

    /**
     * Largeur du décor pour qu'il couvre toujours la vue : la vue, plus de chaque côté ce dont il
     * glisse au maximum (parallaxe) et la plus forte secousse.
     *
     * @param largeurVue largeur de ce que voit la caméra, en pixels du monde
     * @param largeurArene largeur de l'arène, en pixels du monde
     * @return la largeur à donner au décor
     */
    public static float largeurDecor(float largeurVue, float largeurArene) {
        float glissementMax = FACTEUR_PARALLAXE * (largeurArene - largeurVue) / 2;
        return largeurVue + 2 * (glissementMax + AMPLITUDE_SPECIAL);
    }

    /**
     * Fait trembler l'écran. Si un tremblement plus fort est déjà en cours, on le garde.
     *
     * @param force l'amplitude, en pixels du monde (par exemple {@link #AMPLITUDE_FORT})
     */
    public void trembler(float force) {
        if (force >= amplitudeActuelle()) {
            amplitude = force;
            tempsRestant = DUREE_TREMBLEMENT;
        }
    }

    /**
     * Avance le tremblement d'une image et tire un nouveau décalage au hasard.
     *
     * @param delta temps écoulé depuis l'image précédente, en secondes
     */
    public void mettreAJour(float delta) {
        tempsRestant = Math.max(0f, tempsRestant - delta);
        float force = amplitudeActuelle();
        decalageX = MathUtils.random(-1f, 1f) * force;
        decalageY = MathUtils.random(-1f, 1f) * force;
    }

    /**
     * L'amplitude en ce moment : elle décroît en ligne droite jusqu'à 0 à la fin du tremblement.
     *
     * @return l'amplitude, en pixels du monde
     */
    public float amplitudeActuelle() {
        return amplitude * tempsRestant / DUREE_TREMBLEMENT;
    }

    /**
     * Le décalage horizontal du tremblement pour cette image.
     *
     * @return le décalage horizontal de la caméra, en pixels du monde
     */
    public float decalageX() {
        return decalageX;
    }

    /**
     * Le décalage vertical du tremblement pour cette image.
     *
     * @return le décalage vertical de la caméra, en pixels du monde
     */
    public float decalageY() {
        return decalageY;
    }

    /**
     * L'amplitude du tremblement pour un coup reçu.
     *
     * @param force la force du coup (léger, moyen, fort)
     * @return l'amplitude, 0 pour un coup léger (sinon l'écran tremblerait sans arrêt)
     */
    public static float amplitudePour(SonsEtEffets.Force force) {
        return switch (force) {
            case LEGER -> 0f;
            case MOYEN -> AMPLITUDE_MOYEN;
            case FORT -> AMPLITUDE_FORT;
        };
    }
}
