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
    void leDecorCouvreToujoursLaVueMemeQuandIlGlisseEtTremble() {
        // Vue zoomée : 1600 × 0,7 = 1120 de large ; la caméra va de 560 à 1040 dans une arène de 1600
        float largeurVue = 1600 * CameraCombat.ZOOM;
        float largeurDecor = CameraCombat.largeurDecor(largeurVue, 1600);
        float centre = 800;
        for (float cameraX : new float[] {largeurVue / 2, centre, 1600 - largeurVue / 2}) {
            for (float secousse : new float[] {-CameraCombat.AMPLITUDE_SPECIAL, 0, CameraCombat.AMPLITUDE_SPECIAL}) {
                float xDecor = cameraX - largeurDecor / 2
                        + CameraCombat.decalageParallaxe(cameraX, centre, CameraCombat.FACTEUR_PARALLAXE);
                float gaucheVue = cameraX + secousse - largeurVue / 2;
                assertTrue(xDecor <= gaucheVue + 0.001f, "bord gauche visible pour la caméra en " + cameraX);
                assertTrue(xDecor + largeurDecor >= gaucheVue + largeurVue - 0.001f, "bord droit visible en " + cameraX);
            }
        }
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
