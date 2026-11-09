// CoupsNormaux.java — issue #13
// Package : combat.coup
// Rôle : les 6 coups normaux d'un combattant (poing, pied ; debout, accroupi, sauté)
package combat.coup;

import combat.inputs.EntreeJeu;

/**
 * Les 6 coups normaux d'un combattant : poing et pied, debout, accroupis et sautés.
 *
 * <p>Pour l'instant, tout le monde a ceux de Poséidon ({@link #POSEIDON}). La fabrique (#27)
 * les chargera depuis le dossier de chaque dieu.</p>
 *
 * @param poing poing debout
 * @param pied pied debout
 * @param poingAccroupi poing accroupi (bas + poing)
 * @param piedAccroupi pied accroupi (bas + pied)
 * @param poingSaute poing en l'air
 * @param piedSaute pied en l'air
 */
public record CoupsNormaux(Coup poing, Coup pied, Coup poingAccroupi, Coup piedAccroupi,
        Coup poingSaute, Coup piedSaute) {

    /**
     * Frame data de référence de Poséidon (GDD § 5.3), <em>provisoire</em> : à remplacer par
     * les fiches de Robin (#5) et à régler en #21. Le recul n'est pas encore dans le GDD.
     * Les coups sautés n'ont pas de récupération : ils durent jusqu'à l'atterrissage.
     */
    public static final CoupsNormaux POSEIDON = new CoupsNormaux(
            new Coup(new FrameData(4, 3, 8, 14, 10, 6), 40, 20, Hauteur.MILIEU),
            new Coup(new FrameData(8, 4, 16, 18, 14, 9), 80, 35, Hauteur.MILIEU),
            new Coup(new FrameData(5, 3, 9, 13, 9, 6), 35, 15, Hauteur.BAS),
            new Coup(new FrameData(9, 4, 20, 17, 13, 8), 70, 30, Hauteur.BAS),
            new Coup(new FrameData(5, 6, 0, 15, 11, 7), 50, 20, Hauteur.HAUT),
            new Coup(new FrameData(7, 6, 0, 17, 13, 8), 75, 30, Hauteur.HAUT));

    /**
     * Le coup au sol pour ce bouton.
     *
     * @param bouton {@link EntreeJeu#POING} ou {@link EntreeJeu#PIED}
     * @param accroupi vrai si bas est tenu
     * @return le coup debout ou accroupi
     */
    public Coup auSol(EntreeJeu bouton, boolean accroupi) {
        if (bouton == EntreeJeu.POING) {
            return accroupi ? poingAccroupi : poing;
        }
        return accroupi ? piedAccroupi : pied;
    }

    /**
     * Le coup en l'air pour ce bouton.
     *
     * @param bouton {@link EntreeJeu#POING} ou {@link EntreeJeu#PIED}
     * @return le coup sauté
     */
    public Coup enLAir(EntreeJeu bouton) {
        return bouton == EntreeJeu.POING ? poingSaute : piedSaute;
    }
}
