// CommandesMenu.java — issue #37
// Package : combat.vue.ecrans
// Rôle : les touches des menus, au clavier et à la manette (valider, retour, pause)
package combat.vue.ecrans;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.controllers.Controller;
import com.badlogic.gdx.controllers.ControllerMapping;
import com.badlogic.gdx.controllers.Controllers;

/**
 * Les trois commandes des menus, au clavier ou sur n'importe quelle manette branchée :
 * <ul>
 *   <li><b>valider</b> : Entrée, ou A ;</li>
 *   <li><b>retour</b> : Retour arrière (⌫), ou B ;</li>
 *   <li><b>pause</b> : Échap, ou Start.</li>
 * </ul>
 * Appeler {@link #lire()} une fois par image, puis demander {@link #valider()},
 * {@link #retour()} ou {@link #pause()} : chacun n'est vrai qu'à l'image de l'appui.
 */
public final class CommandesMenu {

    private final FrontMontant frontValider = new FrontMontant();
    private final FrontMontant frontRetour = new FrontMontant();
    private final FrontMontant frontPause = new FrontMontant();
    private boolean valider;
    private boolean retour;
    private boolean pause;

    /**
     * Crée les commandes des menus. Rien à préparer.
     */
    public CommandesMenu() {
    }

    /** Lit le clavier et les manettes pour cette image. */
    public void lire() {
        boolean a = Gdx.input.isKeyPressed(Input.Keys.ENTER);
        boolean b = Gdx.input.isKeyPressed(Input.Keys.BACKSPACE);
        boolean start = Gdx.input.isKeyPressed(Input.Keys.ESCAPE);
        for (Controller manette : Controllers.getControllers()) {
            if (!manette.isConnected()) {
                continue;
            }
            ControllerMapping c = manette.getMapping();
            a |= appuye(manette, c.buttonA);
            b |= appuye(manette, c.buttonB);
            start |= appuye(manette, c.buttonStart);
        }
        valider = frontValider.mettreAJour(a);
        retour = frontRetour.mettreAJour(b);
        pause = frontPause.mettreAJour(start);
    }

    private static boolean appuye(Controller manette, int code) {
        return code != ControllerMapping.UNDEFINED && manette.getButton(code);
    }

    /**
     * La commande valider, seulement à l'image de l'appui.
     *
     * @return vrai si Entrée ou A vient d'être appuyé
     */
    public boolean valider() {
        return valider;
    }

    /**
     * La commande retour, seulement à l'image de l'appui.
     *
     * @return vrai si Retour arrière ou B vient d'être appuyé
     */
    public boolean retour() {
        return retour;
    }

    /**
     * La commande pause, seulement à l'image de l'appui.
     *
     * @return vrai si Échap ou Start vient d'être appuyé
     */
    public boolean pause() {
        return pause;
    }
}
