// Physique.java — issue #12
// Package : combat.combattant
// Rôle : les chiffres de déplacement et de l'arène (GDD § 4 et § 5.2), en pixels du monde et en ticks
package combat.combattant;

/**
 * Chiffres de déplacement et de l'arène, tirés du GDD (§ 4 et § 5.2).
 *
 * <p>Distances en pixels du monde, vitesses en pixels par tick, y vers le haut (sol à 0).
 * Valeurs <em>provisoires</em> de Poséidon : les vitesses propres à chaque dieu iront dans
 * {@code Statistiques} (#5), et le réglage fin se fera en #21.</p>
 */
public final class Physique {

    /** Largeur de l'arène, d'un mur à l'autre. */
    public static final float LARGEUR_ARENE = 1600;
    /** Milieu de l'arène. */
    public static final float CENTRE_ARENE = LARGEUR_ARENE / 2;
    /** Distance entre le centre de l'arène et chaque combattant au début d'un round. */
    public static final float ECART_DEPART = 150;
    /** Position de départ du joueur 1 (à gauche, il regarde à droite). */
    public static final float X_DEPART_J1 = CENTRE_ARENE - ECART_DEPART;
    /** Position de départ du joueur 2 (à droite, il regarde à gauche). */
    public static final float X_DEPART_J2 = CENTRE_ARENE + ECART_DEPART;

    /** Marche avant. */
    public static final float VITESSE_AVANT = 4;
    /** Marche arrière. */
    public static final float VITESSE_ARRIERE = 3;
    /** Vitesse verticale au départ d'un saut. */
    public static final float VITESSE_SAUT = 15;
    /** Vitesse horizontale d'un saut avant ou arrière, fixée au départ du saut. */
    public static final float VITESSE_SAUT_HORIZONTALE = 4;
    /** Ce que la vitesse verticale perd à chaque tick. */
    public static final float GRAVITE = 0.8f;

    /** Écart maximum entre les deux appuis d'un dash, en ticks (0,2 s). */
    public static final int DELAI_DOUBLE_APPUI = 12;
    /** Vitesse du dash avant, en pixels par tick. */
    public static final float VITESSE_DASH_AVANT = 9;
    /** Durée du dash avant, en ticks (environ 160 px parcourus). */
    public static final int DUREE_DASH_AVANT = 18;
    /** Vitesse du dash arrière, en pixels par tick. */
    public static final float VITESSE_DASH_ARRIERE = 8;
    /** Durée du dash arrière, en ticks (120 px parcourus). */
    public static final int DUREE_DASH_ARRIERE = 15;

    /** Largeur de la boîte de corps. */
    public static final float LARGEUR_CORPS = 80;
    /** Hauteur de la boîte de corps debout (debout, marche, attaque debout…). */
    public static final float HAUTEUR_DEBOUT = 200;
    /** Hauteur de la boîte de corps accroupi. */
    public static final float HAUTEUR_ACCROUPI = 120;
    /** Hauteur de la boîte de corps en l'air (jambes repliées). */
    public static final float HAUTEUR_SAUT = 150;
    /** Hauteur de la boîte de corps allongé (K.O.). */
    public static final float HAUTEUR_ALLONGE = 40;
    /**
     * Au-dessus de cette hauteur (pieds au-dessus du sol), un combattant ne pousse plus
     * l'adversaire : il peut lui sauter par-dessus.
     */
    public static final float HAUTEUR_SANS_POUSSEE = 40;
    /**
     * Écart maximal entre les deux combattants (GDD § 5.2) : ils restent tous les deux à l'écran,
     * même quand la caméra est rapprochée. Celui qui recule au-delà est retenu.
     */
    public static final float ECART_MAX = 800;
    /**
     * Rayon de la zone du spécial : un demi-cercle autour des pieds du lanceur. Si le corps de
     * l'adversaire est dedans à la fin de l'animation, le spécial touche (#38).
     */
    public static final float RAYON_SPECIAL = 300;

    private Physique() {
        // Que des constantes : on ne crée pas d'objet Physique.
    }
}
