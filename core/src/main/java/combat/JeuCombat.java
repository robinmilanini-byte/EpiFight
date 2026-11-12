// JeuCombat.java — issue #6, #17, #20
// Package : combat
// Rôle : classe principale du jeu : crée les deux combattants et ouvre l'écran de combat
package combat;

import com.badlogic.gdx.Game;
import combat.combattant.Combattant;
import combat.combattant.Physique;
import combat.vue.ClavierDeuxJoueurs;
import combat.vue.FightScreen;

/** Classe principale du jeu : deux combattants au clavier, puis l'écran de combat. */
public class JeuCombat extends Game {

    @Override
    public void create() {
        // Chaque combattant lit ses touches au clavier : ZQSD + R T Y F G H, et flèches + I O P J K L
        Combattant p1 = new Combattant(1000, Physique.X_DEPART_J1, ClavierDeuxJoueurs.joueur1());
        Combattant p2 = new Combattant(1000, Physique.X_DEPART_J2, ClavierDeuxJoueurs.joueur2());

        setScreen(new FightScreen(p1, p2));
    }
}
