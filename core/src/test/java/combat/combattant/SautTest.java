// SautTest.java — issue #12
// Package : combat.combattant
// Rôle : tests du saut : gravité, durée en l'air, saut avant, pas de contrôle en l'air
package combat.combattant;

import static combat.combattant.SourceModifiable.jouerTicks;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import combat.inputs.EntreeJeu;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SautTest {

    private static final float X1 = Physique.X_DEPART_J1;
    private static final float PRECISION = 0.001f;

    private SourceModifiable source;
    private Combattant combattant;

    @BeforeEach
    void preparer() {
        source = new SourceModifiable();
        combattant = new Combattant(1000, X1, source);
    }

    /** Appuie sur ces touches le temps d'un tick (Debout → Saut), puis relâche tout. */
    private void sauter(EntreeJeu... touches) {
        source.appuyer(touches);
        jouerTicks(combattant, 1);
        source.toutRelacher();
    }

    /** Joue des ticks tant qu'il est en l'air ; renvoie le nombre de ticks passés au-dessus du sol. */
    private int ticksEnLAir() {
        int enLAir = 0;
        for (int garde = 0; garde < 100 && !(combattant.etat() instanceof Debout); garde++) {
            jouerTicks(combattant, 1);
            if (combattant.y() > 0) {
                enLAir++;
            }
        }
        return enLAir;
    }

    @Test
    void avecHautIlSaute() {
        sauter(EntreeJeu.HAUT);

        assertInstanceOf(Saut.class, combattant.etat());
    }

    @Test
    void auPremierTickDeSautIlMonteDe15Pixels() {
        sauter(EntreeJeu.HAUT);

        jouerTicks(combattant, 1);

        assertEquals(Physique.VITESSE_SAUT, combattant.y(), PRECISION);
    }

    @Test
    void laGraviteRalentitLaMontee() {
        sauter(EntreeJeu.HAUT);

        jouerTicks(combattant, 2);

        // 15 puis 15 − 0,8
        assertEquals(15 + 14.2f, combattant.y(), PRECISION);
    }

    @Test
    void ilResteEnviron38TicksEnLAirPuisRetombeDebout() {
        sauter(EntreeJeu.HAUT);

        int enLAir = ticksEnLAir();

        assertEquals(38, enLAir);
        assertInstanceOf(Debout.class, combattant.etat());
        assertEquals(0f, combattant.y());
    }

    @Test
    void unSautVerticalNeDeplacePas() {
        sauter(EntreeJeu.HAUT);

        ticksEnLAir();

        assertEquals(X1, combattant.x());
    }

    @Test
    void unSautAvantAvanceDe4PixelsParTick() {
        sauter(EntreeJeu.HAUT, EntreeJeu.DROITE);
        assertEquals(Physique.VITESSE_SAUT_HORIZONTALE, ((Saut) combattant.etat()).vitesseX());

        ticksEnLAir();

        // 39 ticks de vol (38 en l'air + celui de l'atterrissage)
        assertEquals(X1 + 39 * Physique.VITESSE_SAUT_HORIZONTALE, combattant.x(), PRECISION);
    }

    @Test
    void unSautArriereRecule() {
        sauter(EntreeJeu.HAUT, EntreeJeu.GAUCHE);

        ticksEnLAir();

        assertTrue(combattant.x() < X1);
    }

    @Test
    void enLAirLesDirectionsNeChangentRien() {
        sauter(EntreeJeu.HAUT);
        jouerTicks(combattant, 5);

        source.appuyer(EntreeJeu.DROITE);
        jouerTicks(combattant, 10);

        assertEquals(X1, combattant.x());
        assertInstanceOf(Saut.class, combattant.etat());
    }

    @Test
    void enLAirIlNePeutPasSauterUneDeuxiemeFois() {
        sauter(EntreeJeu.HAUT);
        jouerTicks(combattant, 30);
        float hauteur = combattant.y();

        source.appuyer(EntreeJeu.HAUT);
        jouerTicks(combattant, 1);

        assertTrue(combattant.y() < hauteur, "il continue de descendre");
    }

    @Test
    void enMarcheAvecHautIlFaitUnSautAvant() {
        source.appuyer(EntreeJeu.DROITE);
        jouerTicks(combattant, 3);

        source.appuyer(EntreeJeu.HAUT);
        jouerTicks(combattant, 1);

        assertInstanceOf(Saut.class, combattant.etat());
        assertEquals(Physique.VITESSE_SAUT_HORIZONTALE, ((Saut) combattant.etat()).vitesseX());
    }
}
