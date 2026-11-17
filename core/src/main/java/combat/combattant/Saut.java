// Saut.java — issue #12
// Package : combat.combattant
// Rôle : état « saut » (en l'air, trajectoire fixée au départ)
package combat.combattant;

import combat.coup.CoupsNormaux;
import combat.inputs.EntreeJeu;

/**
 * Le combattant est en l'air. Sa vitesse horizontale est fixée au départ du saut : pas de
 * contrôle en l'air, pas de double saut (GDD § 5.2). Il revient debout à l'atterrissage.
 */
public class Saut implements EtatCombattant {

    private final float vitesseX;

    /**
     * Crée l'état saut. Le combattant doit déjà avoir décollé ({@link #depuis(Combattant)}).
     *
     * @param vitesseX vitesse horizontale dans le monde, en pixels par tick
     */
    public Saut(float vitesseX) {
        this.vitesseX = vitesseX;
    }

    /**
     * Fait décoller le combattant : saut vertical, avant ou arrière selon la direction tenue.
     *
     * @param combattant le combattant qui saute
     * @return l'état saut
     */
    static Saut depuis(Combattant combattant) {
        float relatif = combattant.directionRelative() * Physique.VITESSE_SAUT_HORIZONTALE;
        combattant.decoller(Physique.VITESSE_SAUT);
        return new Saut(combattant.versLeMonde(relatif));
    }

    @Override
    public EtatCombattant tick(Combattant combattant) {
        if (voler(combattant, vitesseX)) {
            return new Debout();
        }
        for (EntreeJeu bouton : CoupsNormaux.BOUTONS) {
            if (combattant.vientDAppuyer(bouton)) {
                return new AttaqueSautee(combattant.coups().enLAir(bouton), vitesseX);
            }
        }
        return this;
    }

    /**
     * Un tick de vol : avance à l'horizontale, puis gravité.
     *
     * @param combattant le combattant en l'air
     * @param vitesseX vitesse horizontale dans le monde
     * @return vrai s'il vient d'atterrir
     */
    static boolean voler(Combattant combattant, float vitesseX) {
        combattant.deplacer(vitesseX);
        return combattant.appliquerGravite();
    }

    /**
     * Vitesse horizontale du saut (pour les tests et la vue).
     *
     * @return la vitesse dans le monde, en pixels par tick
     */
    public float vitesseX() {
        return vitesseX;
    }

    @Override
    public float hauteurCorps() {
        return Physique.HAUTEUR_SAUT;
    }

    @Override
    public Pose pose() {
        return Pose.SAUT;
    }
}
