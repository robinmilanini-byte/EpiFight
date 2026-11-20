package combat.inputs;

import com.badlogic.gdx.Input;

/**
 * Les touches du clavier de chaque joueur (codes LibGDX), lues par
 * {@code combat.vue.ClavierDeuxJoueurs}.
 */
public class PlayerControls {

    /** Classe de constantes : on ne l'instancie pas. */
    private PlayerControls() {
    }

    // Joueur 1

    /** Joueur 1 : haut. */
    public static final int P1_UP = Input.Keys.W;
    /** Joueur 1 : bas. */
    public static final int P1_DOWN = Input.Keys.S;
    /** Joueur 1 : gauche. */
    public static final int P1_LEFT = Input.Keys.A;
    /** Joueur 1 : droite. */
    public static final int P1_RIGHT = Input.Keys.D;

    /** Joueur 1 : poing léger. */
    public static final int P1_LP = Input.Keys.R;
    /** Joueur 1 : poing moyen. */
    public static final int P1_MP = Input.Keys.T;
    /** Joueur 1 : poing fort. */
    public static final int P1_HP = Input.Keys.Y;

    /** Joueur 1 : pied léger. */
    public static final int P1_LK = Input.Keys.F;
    /** Joueur 1 : pied moyen. */
    public static final int P1_MK = Input.Keys.G;
    /** Joueur 1 : pied fort. */
    public static final int P1_HK = Input.Keys.H;

    // Joueur 2

    /** Joueur 2 : haut. */
    public static final int P2_UP = Input.Keys.UP;
    /** Joueur 2 : bas. */
    public static final int P2_DOWN = Input.Keys.DOWN;
    /** Joueur 2 : gauche. */
    public static final int P2_LEFT = Input.Keys.LEFT;
    /** Joueur 2 : droite. */
    public static final int P2_RIGHT = Input.Keys.RIGHT;

    /** Joueur 2 : poing léger. */
    public static final int P2_LP = Input.Keys.I;
    /** Joueur 2 : poing moyen. */
    public static final int P2_MP = Input.Keys.O;
    /** Joueur 2 : poing fort. */
    public static final int P2_HP = Input.Keys.P;

    /** Joueur 2 : pied léger. */
    public static final int P2_LK = Input.Keys.K;
    /** Joueur 2 : pied moyen. */
    public static final int P2_MK = Input.Keys.L;
    /** Joueur 2 : pied fort. */
    public static final int P2_HK = Input.Keys.SEMICOLON;
}
