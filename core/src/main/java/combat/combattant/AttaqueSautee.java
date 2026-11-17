// AttaqueSautee.java — issue #12, #13
// Package : combat.combattant
// Rôle : état « attaque sautée » (coup en l'air, jusqu'à l'atterrissage)
package combat.combattant;

import combat.coup.Coup;

/**
 * Le combattant joue un coup en l'air. Il garde la trajectoire de son saut, et le coup dure
 * jusqu'à l'atterrissage (GDD § 5.3) : un seul coup par saut. Après son actif, le coup n'est
 * plus dangereux, mais le combattant ne peut plus rien faire avant le sol.
 */
public class AttaqueSautee implements EtatAttaque {

    private final Coup coup;
    private final float vitesseX;
    private int tickCourant = 1;
    private boolean aTouche;

    /**
     * Crée l'attaque sautée. Elle commence au tick 1 du coup.
     *
     * @param coup le coup sauté à jouer
     * @param vitesseX vitesse horizontale du saut, dans le monde
     */
    public AttaqueSautee(Coup coup, float vitesseX) {
        this.coup = coup;
        this.vitesseX = vitesseX;
    }

    @Override
    public EtatCombattant tick(Combattant combattant) {
        if (Saut.voler(combattant, vitesseX)) {
            return new Debout();
        }
        tickCourant++;
        return this;
    }

    /**
     * Le coup joué (pour les collisions, la vue et les tests).
     *
     * @return le coup
     */
    @Override
    public Coup coup() {
        return coup;
    }

    /**
     * Numéro du tick en cours dans le coup.
     *
     * @return 1 au tick où le bouton est appuyé, puis +1 à chaque tick
     */
    @Override
    public int tickCourant() {
        return tickCourant;
    }

    /**
     * Indique si la hitbox du coup peut toucher pendant ce tick.
     *
     * @return vrai pendant l'actif
     */
    public boolean estActive() {
        return coup.frameData().estActif(tickCourant);
    }

    /**
     * Indique si le coup peut encore toucher : il est actif et n'a pas déjà touché.
     * Un coup ne touche qu'une fois (GDD § 5.3).
     *
     * @return vrai si les collisions peuvent l'appliquer à ce tick
     */
    @Override
    public boolean peutToucher() {
        return estActive() && !aTouche;
    }

    /** Note que le coup a touché (ou a été bloqué) : il ne pourra plus toucher. */
    @Override
    public void marquerTouche() {
        aTouche = true;
    }

    @Override
    public float hauteurCorps() {
        return Physique.HAUTEUR_SAUT;
    }

    @Override
    public Pose pose() {
        return Pose.ATTAQUE;
    }
}
