// EcranPause.java — issue #37
// Package : combat.vue.ecrans
// Rôle : le menu pause, dessiné par-dessus le combat figé
package combat.vue.ecrans;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/**
 * Le menu pause : un voile sombre par-dessus le combat, qui reste visible et figé.
 *
 * <p>Ce n'est pas un {@code Screen} à part : changer d'écran ferait recharger tout le combat
 * (planches, décor, sons) en revenant. Le combat garde la main et dessine ce menu par-dessus.</p>
 */
public final class EcranPause {

    private static final Color VOILE = new Color(0f, 0f, 0f, 0.6f);
    private static final Color DORE = new Color(1f, 0.82f, 0.3f, 1f);

    private final GlyphLayout mesure = new GlyphLayout();

    /**
     * Crée le menu pause. Rien à préparer.
     */
    public EcranPause() {
    }

    /**
     * Dessine le menu pause. Le lot et les formes doivent être fermés ; ils ont déjà la projection
     * de la caméra fixe (celle du HUD).
     *
     * @param lot le lot de dessin
     * @param formes pour le voile
     * @param police la police
     * @param largeur largeur de l'écran, en pixels du monde
     * @param hauteur hauteur de l'écran
     */
    public void dessiner(SpriteBatch lot, ShapeRenderer formes, BitmapFont police, float largeur, float hauteur) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        formes.begin(ShapeRenderer.ShapeType.Filled);
        formes.setColor(VOILE);
        formes.rect(0, 0, largeur, hauteur);
        formes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        float echelleAvant = police.getData().scaleX;
        lot.begin();
        ligne(lot, police, "PAUSE", hauteur * 0.66f, 5f, DORE, largeur);
        ligne(lot, police, "Échap ou Start : reprendre", hauteur * 0.48f, 2.2f, Color.WHITE, largeur);
        ligne(lot, police, "Entrée ou A : recommencer le match", hauteur * 0.40f, 2.2f, Color.WHITE, largeur);
        ligne(lot, police, "Retour arrière ou B : retour au titre", hauteur * 0.32f, 2.2f, Color.WHITE, largeur);
        lot.end();
        police.getData().setScale(echelleAvant);
        police.setColor(Color.WHITE);
    }

    private void ligne(SpriteBatch lot, BitmapFont police, String texte, float y, float echelle, Color couleur,
            float largeur) {
        police.getData().setScale(echelle);
        police.setColor(couleur);
        mesure.setText(police, texte);
        police.draw(lot, texte, (largeur - mesure.width) / 2f, y);
    }
}
