// Statistiques.java — issues #5, #27
// Package : combat.combattant
// Rôle : stats d'un combattant : vie, vitesses avant et arrière
package combat.combattant;

/**
 * Les statistiques d'un dieu : ce qui change d'un combattant à l'autre.
 *
 * <p>Un record : les valeurs ne changent plus une fois créées. Le constructeur refuse
 * les valeurs absurdes, avec un message qui dit laquelle est fausse.</p>
 *
 * @param nom le nom du dieu (pas vide)
 * @param vieMax la vie au début de chaque round (plus de 0)
 * @param vitesseAvant la vitesse de marche vers l'adversaire, en unités par tick (plus de 0)
 * @param vitesseArriere la vitesse de marche en reculant, en unités par tick (plus de 0)
 */
public record Statistiques(String nom, int vieMax, float vitesseAvant, float vitesseArriere) {

    /**
     * Vérifie les valeurs avant de créer les statistiques.
     *
     * @throws IllegalArgumentException si le nom est vide, ou si la vie ou une vitesse est
     *         inférieure ou égale à 0
     */
    public Statistiques {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("nom vide");
        }
        if (vieMax <= 0) {
            throw new IllegalArgumentException("vieMax doit être > 0 : " + vieMax);
        }
        if (vitesseAvant <= 0) {
            throw new IllegalArgumentException("vitesseAvant doit être > 0 : " + vitesseAvant);
        }
        if (vitesseArriere <= 0) {
            throw new IllegalArgumentException("vitesseArriere doit être > 0 : " + vitesseArriere);
        }
    }
}
