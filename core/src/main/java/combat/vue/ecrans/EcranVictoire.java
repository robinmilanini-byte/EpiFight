// EcranVictoire.java — issue #37
// Package : combat.vue.ecrans
// Rôle : écran de victoire : le portrait du gagnant, puis revanche ou retour au titre
package combat.vue.ecrans;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;

/**
 * L'écran de fin de match : le portrait et le nom du gagnant (ou « match nul »).
 * Entrée ou A relance un combat (revanche) ; Retour arrière, B, Échap ou Start ramène au titre.
 */
public class EcranVictoire extends EcranMenu {

    private static final float HAUTEUR_PORTRAIT = 300;

    private final String nomGagnant;
    private final String dossierGagnant;
    private Texture portrait;

    /**
     * Crée l'écran de victoire.
     *
     * @param navigation pour la revanche ou le retour au titre
     * @param nomGagnant le nom du gagnant, ou {@code null} pour un match nul
     * @param dossierGagnant son dossier dans {@code assets/combattants/}, ou {@code null}
     */
    public EcranVictoire(NavigationEcrans navigation, String nomGagnant, String dossierGagnant) {
        super(navigation);
        this.nomGagnant = nomGagnant;
        this.dossierGagnant = dossierGagnant;
    }

    @Override
    protected void charger() {
        if (dossierGagnant != null) {
            portrait = new Texture("combattants/" + dossierGagnant + "/hud_portrait.png");
            portrait.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        }
    }

    @Override
    protected void reagir(CommandesMenu commandes) {
        if (commandes.valider()) {
            navigation.lancerCombat();
        } else if (commandes.retour() || commandes.pause()) {
            navigation.allerAuTitre();
        }
    }

    @Override
    protected void dessinerContenu() {
        if (nomGagnant == null) {
            texteCentre("MATCH NUL", 460, 5f, DORE);
            texteCentre("Les dieux se séparent sans vainqueur.", 340, 2f, Color.LIGHT_GRAY);
        } else {
            imageCentree(portrait, LARGEUR / 2f, 390, HAUTEUR_PORTRAIT);
            texteCentre(nomGagnant.toUpperCase() + " REMPORTE LE TOURNOI !", 200, 3.5f, DORE);
        }
        texteCentre("Entrée ou A : revanche        B ou Échap : retour au titre", 90, 1.8f,
                new Color(1f, 1f, 1f, clignotement()));
    }

    @Override
    protected void liberer() {
        if (portrait != null) {
            portrait.dispose();
        }
    }
}
