// Marche.java — issue #12
// Package : combat.combattant
// Rôle : état « marche » (avance ou recule)
package combat.combattant;

import combat.inputs.EntreeJeu;

/**
 * Le combattant marche : il avance avec DROITE et recule avec GAUCHE.
 *
 * <p>Pour l'instant, il regarde toujours à droite. Le sens du regard (avant / arrière
 * relatifs) viendra plus tard. Le retour à Debout viendra à l'étape 2d.</p>
 */
public class Marche implements EtatCombattant {

    /** Vitesse de marche avant, en pixels par tick (GDD). */
    static final float VITESSE_AVANT = 4;

    /** Vitesse de marche arrière, en pixels par tick (GDD). */
    static final float VITESSE_ARRIERE = 3;

    /** Crée l'état marche. */
    public Marche() {
        // Rien à préparer : l'état n'a pas encore de données.
    }

    @Override
    public EtatCombattant tick(Combattant combattant) {
        boolean droite = combattant.appuie(EntreeJeu.DROITE);
        boolean gauche = combattant.appuie(EntreeJeu.GAUCHE);
        if (droite && !gauche) {
            combattant.deplacer(VITESSE_AVANT);
        } else if (gauche && !droite) {
            combattant.deplacer(-VITESSE_ARRIERE);
        }
        return this;
    }
}
