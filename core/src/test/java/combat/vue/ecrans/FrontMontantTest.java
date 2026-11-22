// FrontMontantTest.java — issue #37
// Package : combat.vue.ecrans
// Rôle : un appui n'est signalé qu'une fois, et pas s'il était déjà tenu en arrivant sur l'écran
package combat.vue.ecrans;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FrontMontantTest {

    @Test
    void unAppuiEstSignaleUneSeuleFois() {
        FrontMontant front = new FrontMontant();
        front.mettreAJour(false);

        assertTrue(front.mettreAJour(true));    // il vient d'être appuyé
        assertFalse(front.mettreAJour(true));   // toujours tenu : rien
        assertFalse(front.mettreAJour(false));  // relâché : rien
        assertTrue(front.mettreAJour(true));    // appuyé de nouveau
    }

    @Test
    void unBoutonDejaTenuEnArrivantNeDeclenchePasDAction() {
        FrontMontant front = new FrontMontant();

        assertFalse(front.mettreAJour(true));   // première image : déjà tenu
        assertFalse(front.mettreAJour(true));
        assertFalse(front.mettreAJour(false));
        assertTrue(front.mettreAJour(true));    // un vrai nouvel appui
    }
}
