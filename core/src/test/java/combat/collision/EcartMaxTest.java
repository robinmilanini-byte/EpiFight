// EcartMaxTest.java — issue #83
// Package : combat.collision
// Rôle : tests de l'écart maximal entre les combattants (ils restent à l'écran quand la caméra est rapprochée)
package combat.collision;

import static org.junit.jupiter.api.Assertions.assertEquals;

import combat.combattant.Combattant;
import combat.combattant.Physique;
import combat.inputs.EntreeJeu;
import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class EcartMaxTest {

    private final Set<EntreeJeu> touchesJ1 = EnumSet.noneOf(EntreeJeu.class);
    private final Set<EntreeJeu> touchesJ2 = EnumSet.noneOf(EntreeJeu.class);

    private Combattant j1;
    private Combattant j2;

    /** Place les deux combattants face à face, J1 à gauche et J2 à droite. */
    private void placer(float x1, float x2) {
        j1 = new Combattant(1000, x1, () -> EnumSet.copyOf(touchesJ1));
        j2 = new Combattant(1000, x2, () -> EnumSet.copyOf(touchesJ2));
        j1.regarderVers(x2);
        j2.regarderVers(x1);
    }

    /** Des ticks dans l'ordre du moteur : touches, états, puis toute l'étape des collisions. */
    private void jouerTicks(int nombre) {
        for (int i = 0; i < nombre; i++) {
            j1.lireEntrees();
            j2.lireEntrees();
            j1.tick();
            j2.tick();
            DetecteurCollisions.resoudre(j1, j2);
        }
    }

    @Test
    void celuiQuiReculeAuDelaDeLEcartMaxEstRetenu() {
        // 1. Préparer : pile à l'écart maximal ; J1 recule (gauche)
        placer(400, 400 + Physique.ECART_MAX);
        touchesJ1.add(EntreeJeu.GAUCHE);

        // 2. Agir
        jouerTicks(20);

        // 3. Vérifier : J1 n'a pas pu reculer, J2 n'a pas été tiré
        assertEquals(400, j1.x(), 0.001f);
        assertEquals(400 + Physique.ECART_MAX, j2.x(), 0.001f);
    }

    @Test
    void siLesDeuxReculentLesDeuxSontRetenus() {
        placer(400, 400 + Physique.ECART_MAX);
        touchesJ1.add(EntreeJeu.GAUCHE);
        touchesJ2.add(EntreeJeu.DROITE);

        jouerTicks(20);

        assertEquals(Physique.ECART_MAX, j2.x() - j1.x(), 0.001f);
        assertEquals(400, j1.x(), 0.001f);
        assertEquals(400 + Physique.ECART_MAX, j2.x(), 0.001f);
    }

    @Test
    void enDessousDeLEcartMaxPersonneNEstRetenu() {
        placer(600, 900);
        touchesJ1.add(EntreeJeu.GAUCHE);

        jouerTicks(11);   // 1 tick pour passer en marche, puis 10 ticks à 3 px

        assertEquals(600 - 10 * Physique.VITESSE_ARRIERE, j1.x(), 0.001f);
        assertEquals(900, j2.x(), 0.001f);
    }

    @Test
    void placesTropLoinSansBougerIlsSeRapprochentMoitieMoitie() {
        placer(300, 300 + Physique.ECART_MAX + 100);

        DetecteurCollisions.limiterEcart(j1, j2);

        assertEquals(350, j1.x(), 0.001f);
        assertEquals(350 + Physique.ECART_MAX, j2.x(), 0.001f);
    }

    @Test
    void lOrdreDesParametresNeComptePas() {
        placer(300, 300 + Physique.ECART_MAX + 100);

        DetecteurCollisions.limiterEcart(j2, j1);

        assertEquals(350, j1.x(), 0.001f);
        assertEquals(350 + Physique.ECART_MAX, j2.x(), 0.001f);
    }
}
