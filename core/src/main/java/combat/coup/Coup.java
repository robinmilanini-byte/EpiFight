// Coup.java — issue #13
// Package : combat.coup
// Rôle : un coup décrit en données : frame data, dégâts, boîtes
package combat.coup;

import combat.collision.Boite;

/**
 * Un coup décrit en données : un même code joue les coups de tous les dieux (GDD § 5.3).
 *
 * @param frameData les phases et les ticks du coup (démarrage, actif, récupération, stuns, gel)
 * @param degats points de vie retirés si le coup touche
 * @param recul pixels dont l'adversaire est repoussé, touché ou en garde
 * @param hauteur haut, milieu ou bas : décide quelle garde le bloque
 * @param hitbox la zone qui frappe, décrite comme si le combattant regardait à droite
 */
public record Coup(FrameData frameData, int degats, int recul, Hauteur hauteur, Boite hitbox) {

    /**
     * Indique si une garde bloque ce coup (GDD § 5.4).
     * Garde debout : bloque haut et milieu. Garde accroupie : bloque bas et milieu.
     *
     * @param gardeAccroupie vrai pour une garde accroupie (bas-arrière), faux pour une garde debout
     * @return vrai si le coup est bloqué
     */
    public boolean estBloque(boolean gardeAccroupie) {
        return switch (hauteur) {
            case MILIEU -> true;
            case BAS -> gardeAccroupie;
            case HAUT -> !gardeAccroupie;
        };
    }
}
