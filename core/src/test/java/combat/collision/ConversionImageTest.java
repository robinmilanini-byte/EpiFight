// ConversionImageTest.java — issue #32
// Package : combat.collision
// Rôle : tests de la conversion entre pixels de l'image et Boite du combattant
package combat.collision;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ConversionImageTest {

    // Image de 256 pixels, milieu du corps à 125, pieds à 14 pixels du bas, 1 pixel = 0.5 du monde
    private final ConversionImage conversion = new ConversionImage(125, 14, 0.5f, 256);

    private static void assertBoite(Boite attendue, Boite reelle) {
        assertEquals(attendue.x(), reelle.x(), 0.001f, "x");
        assertEquals(attendue.y(), reelle.y(), 0.001f, "y");
        assertEquals(attendue.largeur(), reelle.largeur(), 0.001f, "largeur");
        assertEquals(attendue.hauteur(), reelle.hauteur(), 0.001f, "hauteur");
    }

    // --- pixels → Boite ---

    @Test
    void unRectangleTraceDevantLesPiedsDonneLaBonneBoite() {
        // 1. Préparer : de (145, 200) à (185, 150), les y étant comptés depuis le haut de l'image
        // 2. Agir
        Boite boite = conversion.versBoite(145, 200, 185, 150);

        // 3. Vérifier : x = (145 - 125) × 0.5 ; bas à 256 - 200 = 56 du bas, donc y = (56 - 14) × 0.5
        assertBoite(new Boite(10, 21, 20, 25), boite);
    }

    @Test
    void lOrdreDesDeuxCoinsNeChangeRien() {
        Boite normal = conversion.versBoite(145, 200, 185, 150);
        Boite inverse = conversion.versBoite(185, 150, 145, 200);
        Boite autreDiagonale = conversion.versBoite(145, 150, 185, 200);

        assertBoite(normal, inverse);
        assertBoite(normal, autreDiagonale);
    }

    @Test
    void uneBoiteSurLAncreEstEnZeroZero() {
        // Coin bas-gauche pile sur le milieu du corps, au niveau des pieds : (125, 256 - 14)
        Boite boite = conversion.versBoite(125, 242, 145, 222);

        assertBoite(new Boite(0, 0, 10, 10), boite);
    }

    @Test
    void uneBoiteDerriereLeCorpsOuSousLesPiedsADesValeursNegatives() {
        Boite boite = conversion.versBoite(105, 250, 115, 240);

        assertEquals(-10f, boite.x(), 0.001f);
        assertEquals(-4f, boite.y(), 0.001f);       // bas à 6 du bas de l'image : (6 - 14) × 0.5
    }

    // --- Boite → pixels, et retour ---

    @Test
    void uneBoiteSeDessineLaOuOnLAvaitTracee() {
        Boite boite = conversion.versBoite(145, 200, 185, 150);

        ConversionImage.RectanglePixels rectangle = conversion.versPixels(boite);

        assertEquals(145f, rectangle.gauche(), 0.001f);
        assertEquals(150f, rectangle.haut(), 0.001f);
        assertEquals(40f, rectangle.largeur(), 0.001f);
        assertEquals(50f, rectangle.hauteur(), 0.001f);
    }

    // --- valeurs refusées ---

    @Test
    void uneEchelleNulleEstRefusee() {
        assertThrows(IllegalArgumentException.class, () -> new ConversionImage(125, 14, 0, 256));
    }

    @Test
    void uneTailleNegativeEstRefusee() {
        assertThrows(IllegalArgumentException.class, () -> new ConversionImage(125, 14, 0.5f, -256));
    }
}
