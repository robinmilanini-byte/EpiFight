// AttaqueTest.java — issue #12, #13
// Package : combat.combattant
// Rôle : tests des attaques : le coup joué, frames actives au tick près, coup dans le vide, en l'air
package combat.combattant;

import static combat.combattant.SourceModifiable.jouerTicks;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import combat.coup.Coup;
import combat.coup.CoupsNormaux;
import combat.coup.FrameData;
import combat.coup.Hauteur;
import combat.inputs.EntreeJeu;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AttaqueTest {

    private static final float X1 = Physique.X_DEPART_J1;
    private static final CoupsNormaux COUPS = CoupsNormaux.POSEIDON;

    private SourceModifiable source;
    private Combattant combattant;

    @BeforeEach
    void preparer() {
        source = new SourceModifiable();
        combattant = new Combattant(1000, X1, source);
    }

    /** Appuie sur ces touches le temps d'un tick, puis relâche tout. */
    private void appuyerUnTick(EntreeJeu... touches) {
        source.appuyer(touches);
        jouerTicks(combattant, 1);
        source.toutRelacher();
    }

    private Attaque attaque() {
        return assertInstanceOf(Attaque.class, combattant.etat());
    }

    @Test
    void avecPoingIlJoueSonCoupDePoing() {
        appuyerUnTick(EntreeJeu.POING);

        assertSame(COUPS.poing(), attaque().coup());
        assertFalse(attaque().estAccroupi());
    }

    @Test
    void leTickOuOnAppuieEstLePremierTickDuCoup() {
        appuyerUnTick(EntreeJeu.POING);

        assertEquals(1, attaque().tickCourant());
    }

    @Test
    void lePoingEstActifExactementAuxTicks5A7() {
        appuyerUnTick(EntreeJeu.POING); // tick 1 du coup

        for (int tick = 1; tick <= 15; tick++) {
            assertEquals(tick, attaque().tickCourant());
            boolean attendu = tick >= 5 && tick <= 7;
            assertEquals(attendu, attaque().estActive(), "tick " + tick);
            jouerTicks(combattant, 1);
        }
    }

    @Test
    void unPoingDansLeVideVaJusquAuBoutDeSaRecuperation() {
        int duree = COUPS.poing().frameData().dureeTotale(); // 15
        appuyerUnTick(EntreeJeu.POING);

        jouerTicks(combattant, duree - 1);
        assertInstanceOf(Attaque.class, combattant.etat());
        assertEquals(duree, attaque().tickCourant()); // dernier tick de récupération

        jouerTicks(combattant, 1);
        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void unPiedDansLeVideDurePlusLongtemps() {
        int duree = COUPS.pied().frameData().dureeTotale(); // 28
        appuyerUnTick(EntreeJeu.PIED);
        assertSame(COUPS.pied(), attaque().coup());

        jouerTicks(combattant, duree - 1);
        assertInstanceOf(Attaque.class, combattant.etat());

        jouerTicks(combattant, 1);
        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void garderLeBoutonEnfonceNeRelancePasLeCoup() {
        source.appuyer(EntreeJeu.POING);

        jouerTicks(combattant, 25);

        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void pendantLAttaqueIlNeMarchePas() {
        appuyerUnTick(EntreeJeu.POING);

        source.appuyer(EntreeJeu.DROITE);
        jouerTicks(combattant, 5);

        assertEquals(X1, combattant.x());
    }

    @Test
    void lePoingPasseAvantLeSaut() {
        source.appuyer(EntreeJeu.POING, EntreeJeu.HAUT);

        jouerTicks(combattant, 1);

        assertInstanceOf(Attaque.class, combattant.etat());
    }

    @Test
    void accroupiIlJoueSonCoupAccroupiEtResteAccroupi() {
        source.appuyer(EntreeJeu.BAS);
        jouerTicks(combattant, 2);

        source.appuyer(EntreeJeu.PIED);
        jouerTicks(combattant, 1);
        assertSame(COUPS.piedAccroupi(), attaque().coup());
        assertTrue(attaque().estAccroupi());
        assertEquals(Physique.HAUTEUR_ACCROUPI, combattant.hauteurCorps());

        jouerTicks(combattant, COUPS.piedAccroupi().frameData().dureeTotale());
        assertInstanceOf(Accroupi.class, combattant.etat());
    }

    @Test
    void unCombattantJoueLesCoupsQuOnLuiDonne() {
        // Un poing très court, pour vérifier que la durée vient bien des données
        Coup eclair = new Coup(new FrameData(1, 1, 1, 5, 5, 2), 10, 5, Hauteur.MILIEU);
        CoupsNormaux coups = new CoupsNormaux(eclair, COUPS.pied(), COUPS.poingAccroupi(),
                COUPS.piedAccroupi(), COUPS.poingSaute(), COUPS.piedSaute());
        combattant = new Combattant(1000, X1, source, coups);

        appuyerUnTick(EntreeJeu.POING);
        assertSame(eclair, attaque().coup());
        assertSame(coups, combattant.coups());

        jouerTicks(combattant, 2);
        assertInstanceOf(Attaque.class, combattant.etat());
        jouerTicks(combattant, 1);
        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void enLAirIlJoueSonCoupSauteJusquALAtterrissage() {
        appuyerUnTick(EntreeJeu.HAUT, EntreeJeu.DROITE);
        jouerTicks(combattant, 5);

        appuyerUnTick(EntreeJeu.PIED);
        AttaqueSautee attaque = assertInstanceOf(AttaqueSautee.class, combattant.etat());
        assertSame(COUPS.piedSaute(), attaque.coup());
        assertEquals(Physique.HAUTEUR_SAUT, combattant.hauteurCorps());

        // Elle garde la trajectoire du saut avant et dure jusqu'au sol :
        // 39 ticks de vol en tout, 6 déjà faits (5 en Saut + celui où il frappe), il en reste 33
        jouerTicks(combattant, 32);
        assertInstanceOf(AttaqueSautee.class, combattant.etat());
        jouerTicks(combattant, 1);
        assertInstanceOf(Debout.class, combattant.etat());
        assertEquals(X1 + 39 * Physique.VITESSE_SAUT_HORIZONTALE, combattant.x(), 0.001f);
    }

    @Test
    void lePiedSauteEstActifExactementAuxTicks8A13() {
        // Pied sauté : démarrage 7, actif 6, puis inactif jusqu'à l'atterrissage
        appuyerUnTick(EntreeJeu.HAUT);
        appuyerUnTick(EntreeJeu.PIED); // tick 1 du coup

        for (int tick = 1; tick <= 20; tick++) {
            AttaqueSautee attaque = assertInstanceOf(AttaqueSautee.class, combattant.etat());
            assertEquals(tick, attaque.tickCourant());
            boolean attendu = tick >= 8 && tick <= 13;
            assertEquals(attendu, attaque.estActive(), "tick " + tick);
            jouerTicks(combattant, 1);
        }
    }

    @Test
    void enLAirAvecPoingIlJoueSonPoingSaute() {
        appuyerUnTick(EntreeJeu.HAUT);

        appuyerUnTick(EntreeJeu.POING);

        AttaqueSautee attaque = assertInstanceOf(AttaqueSautee.class, combattant.etat());
        assertSame(COUPS.poingSaute(), attaque.coup());
    }

    // --- Un coup ne touche qu'une fois ---

    @Test
    void pendantLeDemarrageLeCoupNePeutPasToucher() {
        appuyerUnTick(EntreeJeu.POING); // tick 1 : démarrage

        assertFalse(attaque().peutToucher());
    }

    @Test
    void pendantLActifLeCoupPeutToucher() {
        appuyerUnTick(EntreeJeu.POING);
        jouerTicks(combattant, 4); // tick 5 : premier tick actif

        assertTrue(attaque().peutToucher());
    }

    @Test
    void apresAvoirToucheLeCoupNePeutPlusToucher() {
        appuyerUnTick(EntreeJeu.POING);
        jouerTicks(combattant, 4); // tick 5
        attaque().marquerTouche();

        jouerTicks(combattant, 1); // tick 6 : encore actif

        assertTrue(attaque().estActive());
        assertFalse(attaque().peutToucher());
    }

    @Test
    void leCoupSuivantPeutDeNouveauToucher() {
        appuyerUnTick(EntreeJeu.POING);
        jouerTicks(combattant, 4);
        attaque().marquerTouche();
        jouerTicks(combattant, COUPS.poing().frameData().dureeTotale()); // fin du coup
        assertInstanceOf(Debout.class, combattant.etat());

        appuyerUnTick(EntreeJeu.POING); // nouveau coup = nouvel état Attaque
        jouerTicks(combattant, 4);

        assertTrue(attaque().peutToucher());
    }

    @Test
    void unCoupSauteNeToucheAussiQuUneFois() {
        appuyerUnTick(EntreeJeu.HAUT);
        appuyerUnTick(EntreeJeu.POING); // tick 1 du poing sauté (démarrage 5)
        AttaqueSautee attaque = assertInstanceOf(AttaqueSautee.class, combattant.etat());
        assertFalse(attaque.peutToucher());

        jouerTicks(combattant, 5); // tick 6 : premier tick actif
        assertTrue(attaque.peutToucher());

        attaque.marquerTouche();
        jouerTicks(combattant, 1); // tick 7 : encore actif
        assertTrue(attaque.estActive());
        assertFalse(attaque.peutToucher());
    }
}
