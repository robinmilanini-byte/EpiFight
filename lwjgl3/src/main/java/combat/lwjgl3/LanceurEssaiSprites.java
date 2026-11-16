// LanceurEssaiSprites.java — essai de l'issue #23 (sprites de Poséidon)
// Package : combat.lwjgl3
// Rôle : lance l'écran d'essai des sprites, sans toucher au vrai lanceur
package combat.lwjgl3;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import combat.combattant.Combattant;
import combat.combattant.Physique;
import combat.vue.ClavierDeuxJoueurs;
import combat.vue.essai.EcranEssaiSprites;

/** Point d'entrée de l'essai : {@code ./gradlew --init-script essai-sprites.gradle lwjgl3:essaiSprites}. */
public class LanceurEssaiSprites {

    /**
     * Ouvre la fenêtre d'essai.
     *
     * @param args non utilisés
     */
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("EpiFight - essai des sprites");
        config.setWindowedMode(1280, 720);
        config.useVsync(true);
        config.setForegroundFPS(60);
        new Lwjgl3Application(new Game() {
            @Override
            public void create() {
                Combattant p1 = new Combattant(1000, Physique.X_DEPART_J1, ClavierDeuxJoueurs.joueur1());
                Combattant p2 = new Combattant(1000, Physique.X_DEPART_J2, ClavierDeuxJoueurs.joueur2());
                setScreen(new EcranEssaiSprites(p1, p2));
            }
        }, config);
    }
}
