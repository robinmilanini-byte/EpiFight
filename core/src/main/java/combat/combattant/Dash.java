// Dash.java — issue #75
// Package : combat.combattant
// Rôle : état « dash » (petit bond rapide vers l'avant ou l'arrière, après un double appui)
package combat.combattant;

/**
 * Le combattant fait un dash : il glisse vite vers l'avant ou l'arrière pendant une durée
 * fixe, puis revient debout. On le lance par un double appui sur avant ou sur arrière,
 * depuis {@link Debout} ou {@link Marche} (voir {@link Combattant#dashDemande()}).
 *
 * <p>Pendant le dash, il ne peut ni attaquer, ni se garder, ni se retourner : c'est un
 * engagement, comme dans Street Fighter.</p>
 */
public class Dash implements EtatCombattant {

    private final int sens;
    private int ticksRestants;

    /**
     * Crée l'état dash.
     *
     * @param sens 1 pour un dash avant, -1 pour un dash arrière
     */
    public Dash(int sens) {
        if (sens != 1 && sens != -1) {
            throw new IllegalArgumentException("sens doit être 1 ou -1 : " + sens);
        }
        this.sens = sens;
        this.ticksRestants = estAvant() ? Physique.DUREE_DASH_AVANT : Physique.DUREE_DASH_ARRIERE;
    }

    @Override
    public EtatCombattant tick(Combattant combattant) {
        float vitesse = estAvant() ? Physique.VITESSE_DASH_AVANT : -Physique.VITESSE_DASH_ARRIERE;
        combattant.deplacer(combattant.versLeMonde(vitesse));
        ticksRestants--;
        return ticksRestants > 0 ? this : new Debout();
    }

    /**
     * Sens du dash (pour la vue et les tests).
     *
     * @return vrai pour un dash avant, faux pour un dash arrière
     */
    public boolean estAvant() {
        return sens > 0;
    }

    @Override
    public Pose pose() {
        return Pose.DASH;
    }
}
