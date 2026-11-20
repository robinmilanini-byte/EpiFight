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

    /**
     * Distance entre un point et la boîte : 0 si le point est dedans, sinon la distance au point
     * le plus proche du bord.
     *
     * @param px x du point, en pixels du monde
     * @param py y du point, en pixels du monde
     * @return la distance, en pixels du monde
     */
    public float distanceAuPoint(float px, float py) {
        // le point de la boîte le plus proche : on « colle » le point dans la boîte
        float procheX = Math.max(x, Math.min(px, x + largeur));
        float procheY = Math.max(y, Math.min(py, y + hauteur));
        float dx = px - procheX;
        float dy = py - procheY;
        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    /**
     * Place cette boîte, décrite par rapport au combattant, dans le monde.
     * La boîte est décrite comme s'il regardait à droite : x = distance devant le milieu
     * du corps, y = hauteur au-dessus des pieds. S'il regarde à gauche, elle est retournée
     * en miroir.
     *
     * @param xCombattant position du combattant (le milieu de son corps)
     * @param yCombattant hauteur de ses pieds (0 au sol)
     * @param regardeVersDroite vrai s'il regarde vers la droite
     * @return la boîte dans le monde
     */
    public Boite enMonde(float xCombattant, float yCombattant, boolean regardeVersDroite) {
        // la hauteur ne dépend pas du sens du regard
        float yMonde = yCombattant + y;
        if (regardeVersDroite) {
            // à droite : il suffit d'ajouter la distance devant
            return new Boite(xCombattant + x, yMonde, largeur, hauteur);
        }
        // à gauche, en miroir : on recule de la distance devant, puis de toute la largeur
        return new Boite(xCombattant - x - largeur, yMonde, largeur, hauteur);
    }
}
