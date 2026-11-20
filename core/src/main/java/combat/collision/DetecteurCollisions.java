// DetecteurCollisions.java — issue #15
// Package : combat.collision
// Rôle : détecte les touches et repousse les combattants
package combat.collision;

import combat.combattant.Combattant;
import combat.combattant.EtatAttaque;
import combat.combattant.Physique;

/**
 * L'arbitre des coups : à chaque tick, après que les combattants ont bougé (étape 4 du tick),
 * il regarde si une hitbox active touche la hurtbox de l'adversaire, jamais la sienne.
 *
 * <p>Si les deux se touchent au même tick, les deux coups passent : c'est un échange
 * (GDD § 5.3). On regarde donc d'abord les deux touches, puis on les applique.</p>
 */
public final class DetecteurCollisions {

    /**
     * Toute l'étape 4 du tick (GDD § 5.1), dans l'ordre : les coups qui touchent, puis les corps
     * qui se repoussent, puis l'écart maximal, puis chacun se tourne vers l'autre. C'est ce que reçoit le Match :
     * {@code new Match(j1, j2, () -> DetecteurCollisions.resoudre(j1, j2))}.
     *
     * @param j1 le joueur 1
     * @param j2 le joueur 2
     * @return le nombre de ticks de gel (hitstop) à appliquer, 0 si aucun coup ne touche
     */
    public static int resoudre(Combattant j1, Combattant j2) {
        int gel = resoudreTouches(j1, j2);
        separer(j1, j2);
        limiterEcart(j1, j2);
        j1.regarderVers(j2.x());
        j2.regarderVers(j1.x());
        return gel;
    }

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
        // un défenseur à terre est invulnérable : le coup passe sans toucher (et reste actif)
        if (hitbox != null && !defenseur.estInvulnerable() && hitbox.chevauche(defenseur.hurtbox())) {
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

    /**
     * Indique si l'adversaire est dans la zone du spécial : un demi-cercle de rayon
     * {@link Physique#RAYON_SPECIAL} autour des pieds du lanceur, qui doit toucher son corps.
     * Un adversaire à terre (invulnérable) n'est jamais touché.
     *
     * @param lanceur celui qui lance le spécial
     * @param cible l'adversaire
     * @return vrai si le spécial touche
     */
    public static boolean dansLaZoneSpeciale(Combattant lanceur, Combattant cible) {
        return !cible.estInvulnerable()
                && cible.hurtbox().distanceAuPoint(lanceur.x(), lanceur.y()) <= Physique.RAYON_SPECIAL;
    }

    /**
     * Empêche les combattants de s'éloigner de plus de {@link Physique#ECART_MAX} : l'écart en
     * trop est repris à celui qui s'est éloigné pendant ce tick (comme dans Street Fighter, celui
     * qui recule est retenu, l'autre ne bouge pas). Si les deux se sont éloignés, chacun en
     * proportion ; si aucun (par exemple placés trop loin), moitié-moitié.
     *
     * @param a un combattant
     * @param b l'autre
     */
    public static void limiterEcart(Combattant a, Combattant b) {
        float exces = Math.abs(a.x() - b.x()) - Physique.ECART_MAX;
        if (exces <= 0) {
            return;
        }
        float sens = a.x() >= b.x() ? 1 : -1;   // a est à droite de b : s'éloigner, c'est aller à droite
        float eloignementA = Math.max(0, (a.x() - a.xAvantTick()) * sens);
        float eloignementB = Math.max(0, (b.x() - b.xAvantTick()) * -sens);
        float total = eloignementA + eloignementB;
        float partA = total > 0 ? eloignementA / total : 0.5f;
        // Revenir vers l'autre, c'est s'éloigner de son mur : deplacer ne peut pas être bloqué ici
        a.deplacer(-sens * exces * partA);
        b.deplacer(sens * exces * (1 - partA));
    }

    /**
     * Écarte les deux combattants si leurs pushbox se recouvrent : ils ne se traversent jamais.
     * Chacun recule de la moitié du recouvrement ; si l'un est bloqué par un mur, l'autre
     * recule du reste. Celui qui marche pousse donc l'autre à la moitié de sa vitesse (GDD § 5.2).
     *
     * @param a un combattant
     * @param b l'autre (l'ordre ne compte pas)
     */
    public static void separer(Combattant a, Combattant b) {
        // En l'air, au-dessus de HAUTEUR_SANS_POUSSEE : pas de poussée, il passe par-dessus
        if (a.y() > Physique.HAUTEUR_SANS_POUSSEE || b.y() > Physique.HAUTEUR_SANS_POUSSEE) {
            return;
        }
        if (!a.pushbox().chevauche(b.pushbox())) {
            return;
        }
        // Qui est à gauche ? (à égalité, a est considéré à gauche)
        Combattant gauche = a.x() <= b.x() ? a : b;
        Combattant droite = gauche == a ? b : a;

        // Chacun recule de la moitié
        float recouvrement = recouvrementX(gauche, droite);
        gauche.deplacer(-recouvrement / 2);
        droite.deplacer(recouvrement / 2);

        // Contre un mur, l'un n'a pas pu reculer : on pousse les deux du reste
        // (deplacer bloque au mur, donc seul celui qui peut encore bouger recule)
        float reste = recouvrementX(gauche, droite);
        if (reste > 0) {
            gauche.deplacer(-reste);
            droite.deplacer(reste);
        }
    }

    /**
     * De combien les pushbox se recouvrent à l'horizontale.
     *
     * @param gauche le combattant de gauche
     * @param droite le combattant de droite
     * @return le recouvrement en pixels (0 ou moins s'ils ne se recouvrent pas)
     */
    private static float recouvrementX(Combattant gauche, Combattant droite) {
        Boite boiteGauche = gauche.pushbox();
        Boite boiteDroite = droite.pushbox();
        return boiteGauche.x() + boiteGauche.largeur() - boiteDroite.x();
    }

    // Que des méthodes static : on ne crée pas de détecteur avec new
    private DetecteurCollisions() {
    }
}
