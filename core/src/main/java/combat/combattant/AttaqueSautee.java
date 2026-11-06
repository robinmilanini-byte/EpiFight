// AttaqueSautee.java — issue #12
// Package : combat.combattant
// Rôle : état « attaque sautée » (coup en l'air, jusqu'à l'atterrissage)
package combat.combattant;

import combat.inputs.EntreeJeu;

/**
 * Le combattant donne un coup en l'air. Il garde la trajectoire de son saut, et le coup dure
 * jusqu'à l'atterrissage (GDD § 5.3) : un seul coup par saut.
 *
 * <p>Le coup lui-même (frame data, hitbox) viendra avec {@code Coup} (#13).</p>
 */
public class AttaqueSautee implements EtatCombattant {

    private final EntreeJeu bouton;
    private final float vitesseX;

    /**
     * Crée l'attaque sautée.
     *
     * @param bouton le bouton du coup ({@link EntreeJeu#POING} ou {@link EntreeJeu#PIED})
     * @param vitesseX vitesse horizontale du saut, dans le monde
     */
    public AttaqueSautee(EntreeJeu bouton, float vitesseX) {
        this.bouton = bouton;
        this.vitesseX = vitesseX;
    }

    @Override
    public EtatCombattant tick(Combattant combattant) {
        return Saut.voler(combattant, vitesseX) ? new Debout() : this;
    }

    /**
     * Le bouton du coup (pour la vue et pour #13).
     *
     * @return poing ou pied
     */
    public EntreeJeu bouton() {
        return bouton;
    }

    @Override
    public float hauteurCorps() {
        return Physique.HAUTEUR_SAUT;
    }
}
