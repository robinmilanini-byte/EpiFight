// JeuCombat.java — issue #6, #17, #20, #27, #37, #47
// Package : combat
// Rôle : classe principale du jeu : passe d'un écran à l'autre (titre, combat, victoire)
package combat;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import combat.combattant.Combattant;
import combat.combattant.FabriqueCombattant;
import combat.combattant.Physique;
import combat.combattant.SourceEntrees;
import combat.vue.ClavierDeuxJoueurs;
import combat.vue.FightScreen;
import combat.vue.ManetteXbox;
import combat.vue.ecrans.EcranTitre;
import combat.vue.ecrans.EcranVictoire;
import combat.vue.ecrans.NavigationEcrans;

/**
 * Classe principale du jeu : l'écran titre, puis le combat (deux joueurs au clavier ou à la
 * manette), puis l'écran de victoire, et retour au titre, sans redémarrer.
 *
 * <p>Les écrans demandent un changement par {@link NavigationEcrans}. Le changement se fait au
 * début de l'image suivante ({@code postRunnable}) : l'ancien écran finit son image, puis il est
 * libéré ({@code dispose}), car {@code Game.setScreen} ne le fait pas.</p>
 */
public class JeuCombat extends Game implements NavigationEcrans {

    private static final String DIEU_J1 = "poseidon";
    private static final String DIEU_J2 = "zeus";

    /**
     * Crée le jeu. Les écrans et leurs ressources sont créés dans {@link #create()}.
     */
    public JeuCombat() {
    }

    @Override
    public void create() {
        changerEcran(new EcranTitre(this, DIEU_J1, DIEU_J2));
    }

    @Override
    public void allerAuTitre() {
        Gdx.app.postRunnable(() -> changerEcran(new EcranTitre(this, DIEU_J1, DIEU_J2)));
    }

    @Override
    public void lancerCombat() {
        Gdx.app.postRunnable(() -> {
            // Chaque combattant lit son clavier (ZQSD + R T Y F G H, et flèches + I O P K L M)
            // et sa manette Xbox (la 1re branchée pour J1, la 2e pour J2), les deux en même temps
            SourceEntrees j1 = SourceEntrees.reunion(ClavierDeuxJoueurs.joueur1(), new ManetteXbox(0));
            SourceEntrees j2 = SourceEntrees.reunion(ClavierDeuxJoueurs.joueur2(), new ManetteXbox(1));
            Combattant p1 = chargerDieu(DIEU_J1, Physique.X_DEPART_J1, j1);
            Combattant p2 = chargerDieu(DIEU_J2, Physique.X_DEPART_J2, j2);
            changerEcran(new FightScreen(this, p1, p2));
        });
    }

    @Override
    public void afficherVictoire(String nomGagnant, String dossierGagnant) {
        Gdx.app.postRunnable(() -> changerEcran(new EcranVictoire(this, nomGagnant, dossierGagnant)));
    }

    /** Affiche le nouvel écran, puis libère l'ancien (ses images, ses sons, sa musique). */
    private void changerEcran(Screen nouveau) {
        Screen ancien = getScreen();
        setScreen(nouveau);
        if (ancien != null) {
            ancien.dispose();
        }
    }

    @Override
    public void dispose() {
        super.dispose();   // appelle hide() sur l'écran affiché
        if (getScreen() != null) {
            getScreen().dispose();
        }
    }

    /**
     * Lit les fichiers de {@code assets/combattants/<dossier>/} et fabrique le combattant.
     * Le chemin part de {@code assets/}, le dossier de travail du jeu.
     */
    private static Combattant chargerDieu(String dossier, float xDepart, SourceEntrees source) {
        String chemin = "combattants/" + dossier + "/";
        String fiche = Gdx.files.internal(chemin + "fiche.properties").readString("UTF-8");
        String coups = Gdx.files.internal(chemin + "coups.properties").readString("UTF-8");
        return FabriqueCombattant.creer(fiche, coups, xDepart, source);
    }
}
