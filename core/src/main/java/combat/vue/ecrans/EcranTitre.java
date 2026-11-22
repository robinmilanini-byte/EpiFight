// EcranTitre.java — issue #37
// Package : combat.vue.ecrans
// Rôle : écran titre : le nom du jeu, les deux dieux, « Entrée ou A : combattre »
package combat.vue.ecrans;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;

/**
 * L'écran titre : le nom du jeu, les portraits des deux dieux, et l'invitation à combattre.
 * Entrée ou A lance le combat ; Échap ou Start quitte le jeu.
 */
public class EcranTitre extends EcranMenu {

    private static final float HAUTEUR_PORTRAIT = 260;

    private final String dossierJ1;
    private final String dossierJ2;
    private Texture portraitJ1;
    private Texture portraitJ2;

    /**
     * Crée l'écran titre.
     *
     * @param navigation pour lancer le combat
     * @param dossierJ1 le dossier du dieu de J1 (pour son portrait)
     * @param dossierJ2 le dossier du dieu de J2
     */
    public EcranTitre(NavigationEcrans navigation, String dossierJ1, String dossierJ2) {
        super(navigation);
        this.dossierJ1 = dossierJ1;
        this.dossierJ2 = dossierJ2;
    }

    @Override
    protected void charger() {
        portraitJ1 = new Texture("combattants/" + dossierJ1 + "/hud_portrait.png");
        portraitJ2 = new Texture("combattants/" + dossierJ2 + "/hud_portrait.png");
        portraitJ1.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        portraitJ2.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
    }

    @Override
    protected void reagir(CommandesMenu commandes) {
        if (commandes.valider()) {
            navigation.lancerCombat();
        } else if (commandes.pause()) {
            Gdx.app.exit();
        }
    }

    @Override
    protected void dessinerContenu() {
        texteCentre("LE TOURNOI DE L'OLYMPE", 600, 4.5f, DORE);
        texteCentre("Zeus a giflé Poséidon. L'affront se règle au combat.", 500, 1.8f, Color.LIGHT_GRAY);

        imageCentree(portraitJ1, 400, 320, HAUTEUR_PORTRAIT);
        imageCentree(portraitJ2, 1200, 320, HAUTEUR_PORTRAIT);
        texteCentre("contre", 340, 2.5f, Color.WHITE);

        texteCentre("Entrée ou A : combattre", 140, 2.6f, new Color(1f, 1f, 1f, clignotement()));
        texteCentre("Échap ou Start : quitter", 60, 1.5f, Color.GRAY);
    }

    @Override
    protected void liberer() {
        if (portraitJ1 != null) {
            portraitJ1.dispose();
        }
        if (portraitJ2 != null) {
            portraitJ2.dispose();
        }
    }
}
