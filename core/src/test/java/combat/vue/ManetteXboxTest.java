// ManetteXboxTest.java — issue #47
// Package : combat.vue
// Rôle : tests de la traduction manette Xbox -> touches abstraites, sans manette branchée
package combat.vue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.controllers.ControllerMapping;
import combat.inputs.EntreeJeu;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ManetteXboxTest {

    // Codes inventés, dans l'ordre du constructeur de ControllerMapping
    private static final int AXE_X = 0, AXE_Y = 1;
    private static final int A = 10, B = 11, X = 12, Y = 13, RB = 16, R2 = 17, LB = 18;
    private static final int HAUT = 20, BAS = 21, GAUCHE = 22, DROITE = 23;

    /** Une correspondance de test ; r2 = UNDEFINED comme sur ordinateur, ou un vrai bouton. */
    private static ControllerMapping correspondance(int r2) {
        return new ControllerMapping(AXE_X, AXE_Y, 2, 3, A, B, X, Y, 14, 15, 18, ControllerMapping.UNDEFINED, RB, r2,
                24, 25, HAUT, BAS, GAUCHE, DROITE) { };
    }

    /** Une fausse manette : on choisit les boutons enfoncés et la valeur des axes. */
    private static final class FausseManette implements ManetteXbox.Lecture {
        private final Set<Integer> boutons = new HashSet<>();
        private final Map<Integer, Float> axes = new HashMap<>();

        FausseManette boutons(int... codes) {
            for (int code : codes) {
                boutons.add(code);
            }
            return this;
        }

        FausseManette axe(int code, float valeur) {
            axes.put(code, valeur);
            return this;
        }

        @Override
        public boolean bouton(int code) {
            return boutons.contains(code);
        }

        @Override
        public float axe(int code) {
            return axes.getOrDefault(code, 0f);
        }
    }

    private static final ControllerMapping ORDINATEUR = correspondance(ControllerMapping.UNDEFINED);

    @Test
    void auReposAucuneTouche() {
        assertTrue(ManetteXbox.traduire(new FausseManette(), ORDINATEUR).isEmpty());
    }

    @Test
    void laCroixDonneLesQuatreDirections() {
        FausseManette manette = new FausseManette().boutons(HAUT, BAS, GAUCHE, DROITE);

        assertEquals(EnumSet.of(EntreeJeu.HAUT, EntreeJeu.BAS, EntreeJeu.GAUCHE, EntreeJeu.DROITE),
                ManetteXbox.traduire(manette, ORDINATEUR));
    }

    @Test
    void leStickVersLeHautEstNegatif() {
        FausseManette manette = new FausseManette().axe(AXE_Y, -0.9f).axe(AXE_X, 0.8f);

        assertEquals(EnumSet.of(EntreeJeu.HAUT, EntreeJeu.DROITE), ManetteXbox.traduire(manette, ORDINATEUR));
    }

    @Test
    void unStickPeuPencheNeComptePas() {
        FausseManette manette = new FausseManette().axe(AXE_X, 0.3f).axe(AXE_Y, 0.4f);

        assertTrue(ManetteXbox.traduire(manette, ORDINATEUR).isEmpty());
    }

    @Test
    void lesBoutonsSuiventLaDispositionStreetFighter() {
        FausseManette manette = new FausseManette().boutons(X, Y, RB, A, B).axe(ManetteXbox.AXE_GACHETTE_DROITE, 1f);

        assertEquals(EnumSet.of(EntreeJeu.POING_LEGER, EntreeJeu.POING_MOYEN, EntreeJeu.POING_FORT,
                        EntreeJeu.PIED_LEGER, EntreeJeu.PIED_MOYEN, EntreeJeu.PIED_FORT),
                ManetteXbox.traduire(manette, ORDINATEUR));
    }

    @Test
    void laGachetteDroiteSeLitCommeUnAxeSurOrdinateur() {
        FausseManette peuEnfoncee = new FausseManette().axe(ManetteXbox.AXE_GACHETTE_DROITE, 0.2f);
        FausseManette enfoncee = new FausseManette().axe(ManetteXbox.AXE_GACHETTE_DROITE, 0.9f);

        assertTrue(ManetteXbox.traduire(peuEnfoncee, ORDINATEUR).isEmpty());
        assertEquals(EnumSet.of(EntreeJeu.PIED_FORT), ManetteXbox.traduire(enfoncee, ORDINATEUR));
    }

    @Test
    void siLaGachetteEstUnBoutonOnLitLeBouton() {
        ControllerMapping avecR2 = correspondance(R2);

        assertEquals(EnumSet.of(EntreeJeu.PIED_FORT), ManetteXbox.traduire(new FausseManette().boutons(R2), avecR2));
    }

    @Test
    void leSpecialEstXPlusY() {
        FausseManette manette = new FausseManette().boutons(X, Y);

        assertEquals(EnumSet.of(EntreeJeu.POING_LEGER, EntreeJeu.POING_MOYEN), ManetteXbox.traduire(manette, ORDINATEUR));
    }

    @Test
    void leSpecialEstAussiSurLbSeul() {
        FausseManette manette = new FausseManette().boutons(LB);

        assertEquals(EnumSet.of(EntreeJeu.POING_LEGER, EntreeJeu.POING_MOYEN), ManetteXbox.traduire(manette, ORDINATEUR));
    }

    @Test
    void lbIndefiniNeDeclenchePasLeSpecial() {
        ControllerMapping sansLb = new ControllerMapping(AXE_X, AXE_Y, 2, 3, A, B, X, Y, 14, 15,
                ControllerMapping.UNDEFINED, ControllerMapping.UNDEFINED, RB, R2, 24, 25, HAUT, BAS, GAUCHE, DROITE) { };

        assertTrue(ManetteXbox.traduire(new FausseManette().boutons(LB), sansLb).isEmpty());
    }
}
