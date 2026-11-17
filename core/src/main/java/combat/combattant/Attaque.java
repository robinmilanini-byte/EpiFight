// Attaque.java — issue #12, #13
// Package : combat.combattant
// Rôle : état « attaque » au sol (debout ou accroupi) : joue n'importe quel coup, tick par tick
package combat.combattant;

import combat.coup.Coup;
import combat.inputs.EntreeJeu;

/**
 * Le combattant joue un coup au sol. Il ne peut rien faire d'autre jusqu'à la fin de la
 * récupération, même si le coup part dans le vide.
 *
 * <p>Le même code joue tous les coups : la durée et les frames actives viennent des données
 * du {@link Coup}. Le tick où le bouton est appuyé est le tick 1 du coup.</p>
 */
public class Attaque implements EtatAttaque {

    private final Coup coup;
    private final boolean accroupie;
    private int tickCourant = 1;
    private boolean aTouche;

    /**
     * Crée l'attaque. Elle commence au tick 1 du coup.
     *
     * @param coup le coup à jouer
     * @param accroupie vrai pour un coup accroupi
     */
    public Attaque(Coup coup, boolean accroupie) {
        this.coup = coup;
        this.accroupie = accroupie;
    }

    @Override
    public EtatCombattant tick(Combattant combattant) {
        if (tickCourant < coup.frameData().dureeTotale()) {
            tickCourant++;
            return this;
        }
        return accroupie && combattant.appuie(EntreeJeu.BAS) ? new Accroupi() : new Debout();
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
     * @return de 1 à la durée totale du coup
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
    public boolean estAccroupi() {
        return accroupie;
    }

    @Override
    public Pose pose() {
        return Pose.ATTAQUE;
    }
}
