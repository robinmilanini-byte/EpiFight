// ClavierDeuxJoueurs.java — issue #19, #20
// Package : combat.vue
// Rôle : lit le clavier et le traduit en commandes pour J1 et J2
package combat.vue;

import com.badlogic.gdx.Gdx;
import combat.combattant.SourceEntrees;
import combat.inputs.EntreeJeu;
import combat.inputs.PlayerControls;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Lit le clavier et le traduit en touches abstraites pour J1 et J2 (GDD § 3).
 *
 * <p>Chaque joueur reçoit une {@link SourceEntrees} : à chaque tick, le combattant lui demande
 * quelles touches sont tenues. On lit les touches tenues ({@code isKeyPressed}), pas le
 * « juste appuyé » de LibGDX : c'est le combattant qui le calcule, en ticks.</p>
 */
public final class ClavierDeuxJoueurs {

    /**
     * Les touches du joueur 1 : ZQSD pour se déplacer, R T Y pour les poings, F G H pour les pieds.
     *
     * @return une source qui, à chaque appel, regarde les touches tenues du joueur 1
     */
    public static SourceEntrees joueur1() {
        Map<EntreeJeu, Integer> touches = new EnumMap<>(EntreeJeu.class);
        touches.put(EntreeJeu.HAUT, PlayerControls.P1_UP);
        touches.put(EntreeJeu.BAS, PlayerControls.P1_DOWN);
        touches.put(EntreeJeu.GAUCHE, PlayerControls.P1_LEFT);
        touches.put(EntreeJeu.DROITE, PlayerControls.P1_RIGHT);
        touches.put(EntreeJeu.POING_LEGER, PlayerControls.P1_LP);
        touches.put(EntreeJeu.POING_MOYEN, PlayerControls.P1_MP);
        touches.put(EntreeJeu.POING_FORT, PlayerControls.P1_HP);
        touches.put(EntreeJeu.PIED_LEGER, PlayerControls.P1_LK);
        touches.put(EntreeJeu.PIED_MOYEN, PlayerControls.P1_MK);
        touches.put(EntreeJeu.PIED_FORT, PlayerControls.P1_HK);
        return source(touches);
    }

    /**
     * Les touches du joueur 2 : les flèches pour se déplacer, I O P pour les poings, J K L pour
     * les pieds.
     *
     * @return une source qui, à chaque appel, regarde les touches tenues du joueur 2
     */
    public static SourceEntrees joueur2() {
        Map<EntreeJeu, Integer> touches = new EnumMap<>(EntreeJeu.class);
        touches.put(EntreeJeu.HAUT, PlayerControls.P2_UP);
        touches.put(EntreeJeu.BAS, PlayerControls.P2_DOWN);
        touches.put(EntreeJeu.GAUCHE, PlayerControls.P2_LEFT);
        touches.put(EntreeJeu.DROITE, PlayerControls.P2_RIGHT);
        touches.put(EntreeJeu.POING_LEGER, PlayerControls.P2_LP);
        touches.put(EntreeJeu.POING_MOYEN, PlayerControls.P2_MP);
        touches.put(EntreeJeu.POING_FORT, PlayerControls.P2_HP);
        touches.put(EntreeJeu.PIED_LEGER, PlayerControls.P2_LK);
        touches.put(EntreeJeu.PIED_MOYEN, PlayerControls.P2_MK);
        touches.put(EntreeJeu.PIED_FORT, PlayerControls.P2_HK);
        return source(touches);
    }

    /**
     * Fabrique une source à partir d'une table « touche abstraite → touche du clavier ».
     *
     * @param touches la table des touches d'un joueur
     * @return une source qui renvoie les touches abstraites dont la touche du clavier est tenue
     */
    private static SourceEntrees source(Map<EntreeJeu, Integer> touches) {
        return () -> {
            Set<EntreeJeu> tenues = EnumSet.noneOf(EntreeJeu.class);
            for (Map.Entry<EntreeJeu, Integer> paire : touches.entrySet()) {
                if (Gdx.input.isKeyPressed(paire.getValue())) {
                    // la touche est tenue : on ajoute la touche abstraite
                    tenues.add(paire.getKey());
                }
            }
            return tenues;
        };
    }

    // Que des méthodes static : on ne crée pas de clavier avec new
    private ClavierDeuxJoueurs() {
    }
}
