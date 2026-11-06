package combat;

import com.badlogic.gdx.Game;
import combat.combattant.Combattant;
import combat.combattant.Physique;
import combat.combattant.SourceEntrees;
import combat.ui.FightScreen;

public class JeuCombat extends Game {
    @Override
    public void create() {
        SourceEntrees sourceVide = () -> java.util.Collections.emptySet();

        Combattant p1 = new Combattant(1000, Physique.X_DEPART_J1, sourceVide);
        Combattant p2 = new Combattant(1000, Physique.X_DEPART_J2, sourceVide);

        setScreen(new FightScreen(p1, p2));
    }
}