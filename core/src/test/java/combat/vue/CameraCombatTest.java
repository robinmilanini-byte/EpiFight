// CameraCombatTest.java — issue #83
// Package : combat.vue
// Rôle : tests de la parallaxe et du tremblement, sans fenêtre
package combat.vue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CameraCombatTest {

    @Test
    void auMilieuLeDecorNeBougePas() {
        assertEquals(0f, CameraCombat.decalageParallaxe(800, 800, 0.5f), 0.001f);   // tolérance : le calcul peut donner -0.0
    }

    @Test
    void quandLaCameraVaADroiteLeDecorReculeMoinsQueLesCombattants() {
        // La caméra avance de 100 : les combattants reculent de 100 à l'écran, le décor de 50
        assertEquals(-50f, CameraCombat.decalageParallaxe(900, 800, 0.5f), 0.001f);
        assertEquals(50f, CameraCombat.decalageParallaxe(700, 800, 0.5f), 0.001f);
    }

    @Test
    void leDecorAgranditCouvreToujoursLEcran() {
        // La caméra va de 640 à 960 : le décor glisse au plus de 160 × 0,5 = 80,
        // et il dépasse l'écran de (1,1 - 1) × 1600 / 2 = 80 de chaque côté
        float glissementMax = Math.abs(CameraCombat.decalageParallaxe(960, 800, CameraCombat.FACTEUR_PARALLAXE));
        float marge = (CameraCombat.AGRANDISSEMENT_DECOR - 1f) * 1600 / 2;
        assertTrue(glissementMax <= marge + 0.001f);
    }

    @Test
    void leTremblementDecroitJusquAZero() {
        CameraCombat camera = new CameraCombat();
        camera.trembler(CameraCombat.AMPLITUDE_FORT);
        assertEquals(CameraCombat.AMPLITUDE_FORT, camera.amplitudeActuelle(), 0.001f);

        camera.mettreAJour(CameraCombat.DUREE_TREMBLEMENT / 2);
        assertEquals(CameraCombat.AMPLITUDE_FORT / 2, camera.amplitudeActuelle(), 0.001f);
        assertTrue(Math.abs(camera.decalageX()) <= CameraCombat.AMPLITUDE_FORT / 2);

        camera.mettreAJour(CameraCombat.DUREE_TREMBLEMENT);
        assertEquals(0f, camera.amplitudeActuelle(), 0.001f);
        assertEquals(0f, camera.decalageX(), 0.001f);
        assertEquals(0f, camera.decalageY(), 0.001f);
    }

    @Test
    void unPetitTremblementNEcrasePasUnGrandEnCours() {
        CameraCombat camera = new CameraCombat();
        camera.trembler(CameraCombat.AMPLITUDE_SPECIAL);
        camera.trembler(CameraCombat.AMPLITUDE_MOYEN);

        assertEquals(CameraCombat.AMPLITUDE_SPECIAL, camera.amplitudeActuelle(), 0.001f);
    }

    @Test
    void lesCoupsLegersNeFontPasTrembler() {
        assertEquals(0f, CameraCombat.amplitudePour(SonsEtEffets.Force.LEGER), 0.001f);
        assertEquals(CameraCombat.AMPLITUDE_MOYEN, CameraCombat.amplitudePour(SonsEtEffets.Force.MOYEN));
        assertEquals(CameraCombat.AMPLITUDE_FORT, CameraCombat.amplitudePour(SonsEtEffets.Force.FORT));
    }
}
