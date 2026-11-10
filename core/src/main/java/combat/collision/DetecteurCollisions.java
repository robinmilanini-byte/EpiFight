// DetecteurCollisions.java — issue #15
// Package : combat.collision
// Rôle : détecte les touches et repousse les combattants
package combat.collision;

import combat.combattant.Combattant;
import combat.combattant.EtatAttaque;

/**
 * L'arbitre des coups : à chaque tick, après que les combattants ont bougé (étape 4 du tick),
 * il regarde si une hitbox active touche la hurtbox de l'adversaire, jamais la sienne.
 *
 * <p>Si les deux se touchent au même tick, les deux coups passent : c'est un échange
 * (GDD § 5.3). On regarde donc d'abord les deux touches, puis on les applique.</p>
 */
public final class DetecteurCollisions {

    /**
     * Applique les coups qui touchent pendant ce tick.
     *
     * @param j1 le joueur 1
     * @param j2 le joueur 2
     * @return le nombre de ticks de gel (hitstop) à appliquer, 0 si aucun coup ne touche
     */
    public static int resoudreTouches(Combattant j1, Combattant j2) {
        // 1. Regarder : qui touche qui ? (avant de changer quoi que ce soit)
        EtatAttaque attaqueJ1 = attaqueQuiTouche(j1, j2);
        EtatAttaque attaqueJ2 = attaqueQuiTouche(j2, j1);

        // 2. Appliquer : dans les deux sens, pour que l'échange fonctionne
        int gel = 0;
        if (attaqueJ1 != null) {
            gel = Math.max(gel, appliquer(attaqueJ1, j1, j2));
        }
        if (attaqueJ2 != null) {
            gel = Math.max(gel, appliquer(attaqueJ2, j2, j1));
        }
        return gel;
    }

    /**
     * L'attaque de l'attaquant, si sa hitbox active touche la hurtbox du défenseur.
     *
     * @param attaquant celui qui frappe peut-être
     * @param defenseur l'autre (jamais l'attaquant lui-même)
     * @return l'attaque qui touche, ou {@code null}
     */
    private static EtatAttaque attaqueQuiTouche(Combattant attaquant, Combattant defenseur) {
        Boite hitbox = attaquant.hitboxActive(); // null hors actif ou si le coup a déjà touché
        if (hitbox != null && hitbox.chevauche(defenseur.hurtbox())) {
            return (EtatAttaque) attaquant.etat();
        }
        return null;
    }

    /**
     * Applique un coup qui touche : le défenseur le reçoit, le coup est marqué.
     *
     * @param attaque l'attaque qui touche
     * @param attaquant celui qui frappe
     * @param defenseur celui qui reçoit le coup
     * @return le hitstop du coup
     */
    private static int appliquer(EtatAttaque attaque, Combattant attaquant, Combattant defenseur) {
        // un coup ne touche qu'une fois
        attaque.marquerTouche();
        // le défenseur reçoit le coup : dégâts ou garde, recul
        defenseur.subirCoup(attaque.coup(), attaquant);
        return attaque.coup().frameData().hitstop();
    }

    // Que des méthodes static : on ne crée pas de détecteur avec new
    private DetecteurCollisions() {
    }
}
