// JeuCombat.java — issue #6, #17, #20, #27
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

/** Classe principale du jeu : deux combattants au clavier, puis l'écran de combat. */
public class JeuCombat extends Game {

    @Override
    public void create() {
        // Chaque combattant lit ses touches au clavier : ZQSD + R T Y F G H, et flèches + I O P J K L
        Combattant p1 = chargerDieu("poseidon", Physique.X_DEPART_J1, ClavierDeuxJoueurs.joueur1());
        Combattant p2 = chargerDieu("poseidon", Physique.X_DEPART_J2, ClavierDeuxJoueurs.joueur2());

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
