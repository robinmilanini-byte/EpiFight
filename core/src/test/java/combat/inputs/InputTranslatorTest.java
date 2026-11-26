// InputTranslatorTest.java — issue #43
// Package : combat.inputs
// Rôle : la traduction d'une touche absolue en touche relative, selon le sens du regard
package combat.inputs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class InputTranslatorTest {

    @Test
    void enRegardantADroiteLaGaucheEstLarriere() {
        assertEquals(EntreeRelative.ARRIERE, InputTranslator.traduire(EntreeJeu.GAUCHE, true));
        assertEquals(EntreeRelative.AVANT, InputTranslator.traduire(EntreeJeu.DROITE, true));
    }

    @Test
    void enRegardantAGaucheLesDirectionsSinversent() {
        assertEquals(EntreeRelative.AVANT, InputTranslator.traduire(EntreeJeu.GAUCHE, false));
        assertEquals(EntreeRelative.ARRIERE, InputTranslator.traduire(EntreeJeu.DROITE, false));
    }

    @Test
    void hautEtBasNeChangentPas() {
        assertEquals(EntreeRelative.HAUT, InputTranslator.traduire(EntreeJeu.HAUT, true));
        assertEquals(EntreeRelative.BAS, InputTranslator.traduire(EntreeJeu.BAS, false));
    }

    @Test
    void lesBoutonsGardentLeurNomQuelqueSoitLeRegard() {
        EntreeJeu[] boutons = {EntreeJeu.POING_LEGER, EntreeJeu.POING_MOYEN, EntreeJeu.POING_FORT,
                EntreeJeu.PIED_LEGER, EntreeJeu.PIED_MOYEN, EntreeJeu.PIED_FORT};

        for (EntreeJeu bouton : boutons) {
            assertEquals(EntreeRelative.valueOf(bouton.name()), InputTranslator.traduire(bouton, true));
            assertEquals(EntreeRelative.valueOf(bouton.name()), InputTranslator.traduire(bouton, false));
        }
    }
}
