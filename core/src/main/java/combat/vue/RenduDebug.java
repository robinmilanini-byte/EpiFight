// RenduDebug.java — issue #18
// Package : combat.vue
// Rôle : mode debug : boîtes, état, numéro de tick
package combat.vue;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import combat.collision.Boite;
import combat.combattant.Combattant;
import combat.moteur.Match;

/**
 * Le calque du mode debug, posé par-dessus le combat : les boîtes de chaque combattant,
 * son état, le numéro du tick et le gel restant.
 *
 * <p>Il ne fait que lire le modèle. Il n'a pas ses propres outils de dessin : l'écran lui
 * prête les siens, et reste le seul à les libérer ({@code dispose()}).</p>
 */
public class RenduDebug {

    private static final Color COULEUR_HITBOX = Color.RED;
    private static final Color COULEUR_HURTBOX = Color.BLUE;
    private static final Color COULEUR_PUSHBOX = Color.WHITE;

    /** La pushbox est agrandie de ce nombre de pixels de chaque côté, pour ne pas cacher la hurtbox. */
    private static final float ECART_PUSHBOX = 3f;

    /** Taille du texte de debug (la police de l'écran est réglée plus grande pour le HUD). */
    private static final float ECHELLE_TEXTE = 1.2f;
    private static final float MARGE_GAUCHE = 50f;
    private static final float Y_LIGNE_MATCH = 615f;
    /** Hauteur du nom de l'état au-dessus de la tête du combattant. */
    private static final float ECART_TEXTE_TETE = 25f;

    /**
     * Dessine la pushbox, la hurtbox et la hitbox active de chaque combattant.
     * À appeler entre {@code formes.begin(ShapeType.Line)} et {@code formes.end()}.
     *
     * @param formes l'outil de dessin des rectangles, prêté par l'écran
     * @param combattants les combattants à dessiner
     */
    public void dessinerBoites(ShapeRenderer formes, Combattant... combattants) {
        for (Combattant c : combattants) {
            Boite pousse = c.pushbox();
            dessiner(formes, new Boite(pousse.x() - ECART_PUSHBOX, pousse.y() - ECART_PUSHBOX,
                    pousse.largeur() + 2 * ECART_PUSHBOX, pousse.hauteur() + 2 * ECART_PUSHBOX),
                    COULEUR_PUSHBOX);
            dessiner(formes, c.hurtbox(), COULEUR_HURTBOX);
            dessiner(formes, c.hitboxActive(), COULEUR_HITBOX);
        }
    }

    private void dessiner(ShapeRenderer formes, Boite boite, Color couleur) {
        if (boite == null) {
            return; // pas de coup actif : pas de hitbox
        }
        formes.setColor(couleur);
        formes.rect(boite.x(), boite.y(), boite.largeur(), boite.hauteur());
    }

    /**
     * Écrit le numéro du tick et le gel en haut à gauche, et l'état de chaque combattant
     * au-dessus de sa tête. À appeler entre {@code lot.begin()} et {@code lot.end()}.
     *
     * @param lot le lot de dessin, prêté par l'écran
     * @param police la police de l'écran ; son échelle est remise comme avant à la fin
     * @param match le match en cours
     * @param gaucheEcran le bord gauche de l'écran dans le monde (la caméra suit les combattants)
     * @param combattants les combattants dont on écrit l'état
     */
    public void dessinerTexte(SpriteBatch lot, BitmapFont police, Match match, float gaucheEcran,
            Combattant... combattants) {
        float echelleAvant = police.getData().scaleX;
        police.getData().setScale(ECHELLE_TEXTE);

        police.setColor(Color.WHITE);
        police.draw(lot, "Tick " + match.ticksRound() + "   Gel " + match.gelRestant(),
                gaucheEcran + MARGE_GAUCHE, Y_LIGNE_MATCH);

        for (Combattant c : combattants) {
            Boite corps = c.hurtbox();
            police.draw(lot, c.etat().pose().name(),
                    corps.x(), corps.y() + corps.hauteur() + ECART_TEXTE_TETE);
        }

        police.getData().setScale(echelleAvant);
    }
}
