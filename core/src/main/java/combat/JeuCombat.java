package combat;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.utils.ScreenUtils;

/** Classe principale du jeu, partagée par toutes les plateformes. */
public class JeuCombat extends ApplicationAdapter {
    @Override
    public void render() {
        ScreenUtils.clear(0.08f, 0.08f, 0.12f, 1f);
    }
}
