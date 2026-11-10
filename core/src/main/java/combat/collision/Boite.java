// Boite.java — issue #15
// Package : combat.collision
// Rôle : rectangle AABB et test de chevauchement
package combat.collision;

/**
 * Un rectangle droit (AABB) : hitbox, hurtbox ou pushbox. Indépendant de LibGDX.
 *
 * @param x bord gauche, en pixels du monde
 * @param y bord du bas (y vers le haut, sol à 0)
 * @param largeur taille vers la droite
 * @param hauteur taille vers le haut
 */
public record Boite(float x, float y, float largeur, float hauteur) {

    /**
     * Indique si les deux boîtes ont une zone en commun. Bord contre bord ne compte pas.
     *
     * @param autre l'autre boîte
     * @return vrai si elles se recouvrent
     */
    public boolean chevauche(Boite autre) {
        return x < autre.x + autre.largeur      // je commence avant la fin de l'autre (en x)
            && autre.x < x + largeur             // l'autre commence avant ma fin (en x)
            && y < autre.y + autre.hauteur       // pareil à la verticale
            && autre.y < y + hauteur;
    }
}
