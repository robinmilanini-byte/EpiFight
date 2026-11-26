// ManetteXbox.java — issue #47
// Package : combat.vue
// Rôle : lit une manette Xbox (gdx-controllers) et la traduit en touches abstraites, comme le clavier
package combat.vue;

import com.badlogic.gdx.controllers.Controller;
import com.badlogic.gdx.controllers.ControllerMapping;
import com.badlogic.gdx.controllers.Controllers;
import com.badlogic.gdx.utils.Array;
import combat.combattant.SourceEntrees;
import combat.inputs.EntreeJeu;
import java.util.EnumSet;
import java.util.Set;

/**
 * Une manette Xbox, vue comme une {@link SourceEntrees} : elle donne les mêmes touches
 * abstraites que le clavier, donc le modèle ne voit pas la différence.
 *
 * <p>Disposition « Street Fighter » :</p>
 * <pre>
 *   Déplacement : croix ou stick gauche
 *   X = poing léger    Y = poing moyen    RB = poing fort
 *   A = pied léger     B = pied moyen     RT = pied fort
 *   Spécial : LB, ou X + Y (poing léger + poing moyen, comme au clavier)
 * </pre>
 *
 * <p>La manette n° 0 est la première branchée (J1), la n° 1 la deuxième (J2). La liste des
 * manettes est relue à chaque tick : on peut en brancher une en cours de partie.</p>
 */
public final class ManetteXbox implements SourceEntrees {

    /** Au-delà de ce seuil, le stick compte comme une direction (de 0 à 1). */
    static final float SEUIL_STICK = 0.5f;
    /** Au-delà de ce seuil, la gâchette compte comme appuyée (de 0 à 1). */
    static final float SEUIL_GACHETTE = 0.5f;
    /**
     * Sur ordinateur, gdx-controllers ne donne pas les gâchettes comme des boutons
     * ({@code buttonR2} vaut {@link ControllerMapping#UNDEFINED}) : la gâchette droite est l'axe 5.
     */
    static final int AXE_GACHETTE_DROITE = 5;

    private final int numero;

    /**
     * Crée la source d'une manette.
     *
     * @param numero 0 pour la première manette branchée (J1), 1 pour la deuxième (J2)
     */
    public ManetteXbox(int numero) {
        this.numero = numero;
    }

    @Override
    public Set<EntreeJeu> touchesAppuyees() {
        Array<Controller> manettes = Controllers.getControllers();
        if (numero >= manettes.size || !manettes.get(numero).isConnected()) {
            return EnumSet.noneOf(EntreeJeu.class);   // pas (ou plus) de manette : aucune touche
        }
        Controller manette = manettes.get(numero);
        return traduire(new Lecture() {
            @Override
            public boolean bouton(int code) {
                return manette.getButton(code);
            }

            @Override
            public float axe(int code) {
                return manette.getAxis(code);
            }
        }, manette.getMapping());
    }

    /** Ce que la traduction lit sur la manette : séparé de LibGDX pour être testé sans manette. */
    interface Lecture {
        /**
         * @param code le code du bouton (dans la correspondance de la manette)
         * @return vrai s'il est enfoncé
         */
        boolean bouton(int code);

        /**
         * @param code le code de l'axe
         * @return sa valeur : de -1 à 1 pour un stick (haut = négatif), de 0 à 1 pour une gâchette
         */
        float axe(int code);
    }

    /**
     * Traduit l'état de la manette en touches abstraites.
     *
     * @param m ce que la manette renvoie
     * @param c la correspondance boutons ↔ codes de cette manette
     * @return les touches abstraites tenues
     */
    static Set<EntreeJeu> traduire(Lecture m, ControllerMapping c) {
        Set<EntreeJeu> touches = EnumSet.noneOf(EntreeJeu.class);

        // Déplacement : la croix, ou le stick gauche au-delà du seuil
        float x = m.axe(c.axisLeftX);
        float y = m.axe(c.axisLeftY);
        if (appuye(m, c.buttonDpadUp) || y < -SEUIL_STICK) {
            touches.add(EntreeJeu.HAUT);
        }
        if (appuye(m, c.buttonDpadDown) || y > SEUIL_STICK) {
            touches.add(EntreeJeu.BAS);
        }
        if (appuye(m, c.buttonDpadLeft) || x < -SEUIL_STICK) {
            touches.add(EntreeJeu.GAUCHE);
        }
        if (appuye(m, c.buttonDpadRight) || x > SEUIL_STICK) {
            touches.add(EntreeJeu.DROITE);
        }

        // Attaques : poings en haut (X, Y, RB), pieds en bas (A, B, RT)
        ajouterSi(touches, appuye(m, c.buttonX), EntreeJeu.POING_LEGER);
        ajouterSi(touches, appuye(m, c.buttonY), EntreeJeu.POING_MOYEN);
        ajouterSi(touches, appuye(m, c.buttonR1), EntreeJeu.POING_FORT);
        ajouterSi(touches, appuye(m, c.buttonA), EntreeJeu.PIED_LEGER);
        ajouterSi(touches, appuye(m, c.buttonB), EntreeJeu.PIED_MOYEN);
        boolean gachetteDroite = c.buttonR2 != ControllerMapping.UNDEFINED
                ? m.bouton(c.buttonR2)
                : m.axe(AXE_GACHETTE_DROITE) > SEUIL_GACHETTE;
        ajouterSi(touches, gachetteDroite, EntreeJeu.PIED_FORT);

        // Spécial : LB seul vaut poing léger + poing moyen (X + Y). Un appui unique est plus
        // sûr en plein combat que de pincer deux boutons de face avec le même pouce.
        boolean boutonSpecial = appuye(m, c.buttonL1);
        ajouterSi(touches, boutonSpecial, EntreeJeu.POING_LEGER);
        ajouterSi(touches, boutonSpecial, EntreeJeu.POING_MOYEN);
        return touches;
    }

    /** Un bouton que la manette ne connaît pas (UNDEFINED) n'est jamais appuyé. */
    private static boolean appuye(Lecture m, int code) {
        return code != ControllerMapping.UNDEFINED && m.bouton(code);
    }

    private static void ajouterSi(Set<EntreeJeu> touches, boolean appuyee, EntreeJeu touche) {
        if (appuyee) {
            touches.add(touche);
        }
    }
}
