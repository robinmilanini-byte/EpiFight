// JeuCombat.java — issue #6, #17, #20, #27, #47
// Package : combat
// Rôle : classe principale du jeu : charge les deux combattants depuis leurs fichiers et ouvre l'écran de combat
package combat;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import combat.combattant.Combattant;
import combat.combattant.FabriqueCombattant;
import combat.combattant.Physique;
import combat.combattant.SourceEntrees;
import combat.vue.ClavierDeuxJoueurs;
import combat.vue.FightScreen;
import combat.vue.ManetteXbox;

/** Classe principale du jeu : deux combattants au clavier ou à la manette, puis l'écran de combat. */
public class JeuCombat extends Game {

    @Override
    public void create() {
        // Chaque combattant lit son clavier (ZQSD + R T Y F G H, et flèches + I O P J K L)
        // et sa manette Xbox (la 1re branchée pour J1, la 2e pour J2), les deux en même temps
        SourceEntrees j1 = SourceEntrees.reunion(ClavierDeuxJoueurs.joueur1(), new ManetteXbox(0));
        SourceEntrees j2 = SourceEntrees.reunion(ClavierDeuxJoueurs.joueur2(), new ManetteXbox(1));
        Combattant p1 = chargerDieu("poseidon", Physique.X_DEPART_J1, j1);
        Combattant p2 = chargerDieu("zeus", Physique.X_DEPART_J2, j2);

        setScreen(new FightScreen(p1, p2));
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
