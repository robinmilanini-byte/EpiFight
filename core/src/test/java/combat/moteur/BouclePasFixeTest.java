// BouclePasFixeTest.java — issue #11
// Package : combat.moteur
// Rôle : tests de la boucle à pas fixe (tirelire de temps, plafond après un gel)
package combat.moteur;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BouclePasFixeTest {

    private int ticks;
    private BouclePasFixe boucle;

    @BeforeEach
    void creerBoucle() {
        ticks = 0;
        boucle = new BouclePasFixe(() -> ticks++);
    }

    @Test
    void unDeltaDe1Sur60DonneUnTick() {
        int faits = boucle.avancer(1 / 60f);

        assertEquals(1, faits);
        assertEquals(1, ticks);
    }

    @Test
    void leResteAttendDansLaTirelire() {
        boucle.avancer(1 / 120f);
        assertEquals(0, ticks);

        boucle.avancer(1 / 120f);
        assertEquals(1, ticks);
    }

    @Test
    void soixanteImagesDe1Sur60DonnentSoixanteTicks() {
        // Piège des float : additionnés 60 fois, 1/60f ne font pas exactement 1.
        for (int i = 0; i < 60; i++) {
            boucle.avancer(1 / 60f);
        }

        assertEquals(60, ticks);
    }

    @Test
    void unGelDe2SecondesEstPlafonne() {
        int faits = boucle.avancer(2.0f);

        // 0,25 s au plus, soit 15 ticks, et pas 120.
        assertEquals(15, faits);
        assertEquals(Math.round(BouclePasFixe.DELTA_MAX * Chrono.TICKS_PAR_SECONDE), ticks);
    }

    @Test
    void apresUnGelLaTirelireEstVide() {
        boucle.avancer(2.0f);
        boucle.avancer(1 / 120f);

        assertEquals(15, ticks);
    }

    @Test
    void unDeltaNulOuNegatifNeDonneRien() {
        assertEquals(0, boucle.avancer(0f));
        assertEquals(0, boucle.avancer(-1f));
        assertEquals(0, boucle.avancer(Float.NaN));
        assertEquals(0, ticks);
    }
}
