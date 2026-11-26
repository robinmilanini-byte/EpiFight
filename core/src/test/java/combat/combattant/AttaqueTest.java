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

import combat.collision.Boite;
import combat.coup.Coup;
import combat.coup.CoupsDUnBouton;
import combat.coup.CoupsNormaux;
import combat.coup.FrameData;
import combat.coup.Hauteur;
import combat.inputs.EntreeJeu;
import java.util.EnumMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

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
        appuyerUnTick(EntreeJeu.POING_LEGER);

        assertSame(COUPS.auSol(EntreeJeu.POING_LEGER, false), attaque().coup());
        assertFalse(attaque().estAccroupi());
    }

    @Test
    void leTickOuOnAppuieEstLePremierTickDuCoup() {
        appuyerUnTick(EntreeJeu.POING_LEGER);

        assertEquals(1, attaque().tickCourant());
    }

    @Test
    void lePoingEstActifExactementAuxTicks5A7() {
        appuyerUnTick(EntreeJeu.POING_LEGER); // tick 1 du coup

        for (int tick = 1; tick <= 15; tick++) {
            assertEquals(tick, attaque().tickCourant());
            boolean attendu = tick >= 5 && tick <= 7;
            assertEquals(attendu, attaque().estActive(), "tick " + tick);
            jouerTicks(combattant, 1);
        }
    }

    @Test
    void unPoingDansLeVideVaJusquAuBoutDeSaRecuperation() {
        int duree = COUPS.auSol(EntreeJeu.POING_LEGER, false).frameData().dureeTotale(); // 15
        appuyerUnTick(EntreeJeu.POING_LEGER);

        jouerTicks(combattant, duree - 1);
        assertInstanceOf(Attaque.class, combattant.etat());
        assertEquals(duree, attaque().tickCourant()); // dernier tick de récupération

        jouerTicks(combattant, 1);
        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void unPoingAccroupiQuiFinitAvecBasTenuResteAccroupi() {
        int duree = COUPS.auSol(EntreeJeu.POING_LEGER, true).frameData().dureeTotale();
        // Il attaque accroupi et garde BAS tenu jusqu'à la fin de la récupération
        source.appuyer(EntreeJeu.BAS, EntreeJeu.POING_LEGER);
        jouerTicks(combattant, 1);
        source.toutRelacher();

        jouerTicks(combattant, duree - 1);
        assertInstanceOf(Attaque.class, combattant.etat());
        assertTrue(attaque().estAccroupi());

        source.appuyer(EntreeJeu.BAS);
        jouerTicks(combattant, 1);

        assertInstanceOf(Accroupi.class, combattant.etat());
    }

    @Test
    void unPoingAccroupiQuiFinitAvecBasRelacheSeRemetDebout() {
        int duree = COUPS.auSol(EntreeJeu.POING_LEGER, true).frameData().dureeTotale();
        // Il attaque accroupi mais relâche BAS pendant la récupération
        source.appuyer(EntreeJeu.BAS, EntreeJeu.POING_LEGER);
        jouerTicks(combattant, 1);
        source.toutRelacher();

        jouerTicks(combattant, duree);

        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void unPiedDansLeVideDurePlusLongtemps() {
        int duree = COUPS.auSol(EntreeJeu.PIED_MOYEN, false).frameData().dureeTotale(); // 28
        appuyerUnTick(EntreeJeu.PIED_MOYEN);
        assertSame(COUPS.auSol(EntreeJeu.PIED_MOYEN, false), attaque().coup());

        jouerTicks(combattant, duree - 1);
        assertInstanceOf(Attaque.class, combattant.etat());

        jouerTicks(combattant, 1);
        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void garderLeBoutonEnfonceNeRelancePasLeCoup() {
        source.appuyer(EntreeJeu.POING_LEGER);

        jouerTicks(combattant, 25);

        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void pendantLAttaqueIlNeMarchePas() {
        appuyerUnTick(EntreeJeu.POING_LEGER);

        source.appuyer(EntreeJeu.DROITE);
        jouerTicks(combattant, 5);

        assertEquals(X1, combattant.x());
    }

    @Test
    void lePoingPasseAvantLeSaut() {
        source.appuyer(EntreeJeu.POING_LEGER, EntreeJeu.HAUT);

        jouerTicks(combattant, 1);

        assertInstanceOf(Attaque.class, combattant.etat());
    }

    @Test
    void accroupiIlJoueSonCoupAccroupiEtResteAccroupi() {
        source.appuyer(EntreeJeu.BAS);
        jouerTicks(combattant, 2);

        source.appuyer(EntreeJeu.PIED_MOYEN);
        jouerTicks(combattant, 1);
        assertSame(COUPS.auSol(EntreeJeu.PIED_MOYEN, true), attaque().coup());
        assertTrue(attaque().estAccroupi());
        assertEquals(Physique.HAUTEUR_ACCROUPI, combattant.hauteurCorps());

        jouerTicks(combattant, COUPS.auSol(EntreeJeu.PIED_MOYEN, true).frameData().dureeTotale());
        assertInstanceOf(Accroupi.class, combattant.etat());
    }

    @Test
    void unCombattantJoueLesCoupsQuOnLuiDonne() {
        // Un poing très court, pour vérifier que la durée vient bien des données
        Coup eclair = new Coup(new FrameData(1, 1, 1, 5, 5, 2), 10, 5, Hauteur.MILIEU, new Boite(30, 140, 50, 20));
        // On part des coups de Poséidon et on remplace seulement le poing léger debout
        Map<EntreeJeu, CoupsDUnBouton> parBouton = new EnumMap<>(COUPS.parBouton());
        CoupsDUnBouton poingLeger = COUPS.pour(EntreeJeu.POING_LEGER);
        parBouton.put(EntreeJeu.POING_LEGER,
                new CoupsDUnBouton(eclair, poingLeger.accroupi(), poingLeger.saute()));
        CoupsNormaux coups = new CoupsNormaux(parBouton);
        combattant = new Combattant(1000, X1, source, coups);

        appuyerUnTick(EntreeJeu.POING_LEGER);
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

        appuyerUnTick(EntreeJeu.PIED_MOYEN);
        AttaqueSautee attaque = assertInstanceOf(AttaqueSautee.class, combattant.etat());
        assertSame(COUPS.enLAir(EntreeJeu.PIED_MOYEN), attaque.coup());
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
        appuyerUnTick(EntreeJeu.PIED_MOYEN); // tick 1 du coup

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

        appuyerUnTick(EntreeJeu.POING_LEGER);

        AttaqueSautee attaque = assertInstanceOf(AttaqueSautee.class, combattant.etat());
        assertSame(COUPS.enLAir(EntreeJeu.POING_LEGER), attaque.coup());
    }

    // --- Un coup ne touche qu'une fois ---

    @Test
    void pendantLeDemarrageLeCoupNePeutPasToucher() {
        appuyerUnTick(EntreeJeu.POING_LEGER); // tick 1 : démarrage

        assertFalse(attaque().peutToucher());
    }

    @Test
    void pendantLActifLeCoupPeutToucher() {
        appuyerUnTick(EntreeJeu.POING_LEGER);
        jouerTicks(combattant, 4); // tick 5 : premier tick actif

        assertTrue(attaque().peutToucher());
    }

    @Test
    void apresAvoirToucheLeCoupNePeutPlusToucher() {
        appuyerUnTick(EntreeJeu.POING_LEGER);
        jouerTicks(combattant, 4); // tick 5
        attaque().marquerTouche();

        jouerTicks(combattant, 1); // tick 6 : encore actif

        assertTrue(attaque().estActive());
        assertFalse(attaque().peutToucher());
    }

    @Test
    void leCoupSuivantPeutDeNouveauToucher() {
        appuyerUnTick(EntreeJeu.POING_LEGER);
        jouerTicks(combattant, 4);
        attaque().marquerTouche();
        jouerTicks(combattant, COUPS.auSol(EntreeJeu.POING_LEGER, false).frameData().dureeTotale()); // fin du coup
        assertInstanceOf(Debout.class, combattant.etat());

        appuyerUnTick(EntreeJeu.POING_LEGER); // nouveau coup = nouvel état Attaque
        jouerTicks(combattant, 4);

        assertTrue(attaque().peutToucher());
    }

    @Test
    void unCoupSauteNeToucheAussiQuUneFois() {
        appuyerUnTick(EntreeJeu.HAUT);
        appuyerUnTick(EntreeJeu.POING_LEGER); // tick 1 du poing sauté (démarrage 5)
        AttaqueSautee attaque = assertInstanceOf(AttaqueSautee.class, combattant.etat());
        assertFalse(attaque.peutToucher());

        jouerTicks(combattant, 5); // tick 6 : premier tick actif
        assertTrue(attaque.peutToucher());

        attaque.marquerTouche();
        jouerTicks(combattant, 1); // tick 7 : encore actif
        assertTrue(attaque.estActive());
        assertFalse(attaque.peutToucher());
    }

    // --- Les 6 boutons (léger, moyen, fort ; poing et pied) ---

    @ParameterizedTest
    @EnumSource(value = EntreeJeu.class, names = {
        "POING_LEGER", "POING_MOYEN", "POING_FORT", "PIED_LEGER", "PIED_MOYEN", "PIED_FORT"})
    void chaqueBoutonJoueSonCoupDebout(EntreeJeu bouton) {
        appuyerUnTick(bouton);

        assertSame(COUPS.auSol(bouton, false), attaque().coup());
    }

    @ParameterizedTest
    @EnumSource(value = EntreeJeu.class, names = {
        "POING_LEGER", "POING_MOYEN", "POING_FORT", "PIED_LEGER", "PIED_MOYEN", "PIED_FORT"})
    void chaqueBoutonJoueSonCoupAccroupi(EntreeJeu bouton) {
        source.appuyer(EntreeJeu.BAS);
        jouerTicks(combattant, 1);

        source.appuyer(bouton);
        jouerTicks(combattant, 1);

        assertSame(COUPS.auSol(bouton, true), attaque().coup());
        assertTrue(attaque().estAccroupi());
    }

    @ParameterizedTest
    @EnumSource(value = EntreeJeu.class, names = {
        "POING_LEGER", "POING_MOYEN", "POING_FORT", "PIED_LEGER", "PIED_MOYEN", "PIED_FORT"})
    void chaqueBoutonJoueSonCoupSaute(EntreeJeu bouton) {
        appuyerUnTick(EntreeJeu.HAUT);

        appuyerUnTick(bouton);

        AttaqueSautee attaque = assertInstanceOf(AttaqueSautee.class, combattant.etat());
        assertSame(COUPS.enLAir(bouton), attaque.coup());
    }

    @Test
    void unCoupFortDurePlusLongtempsQuUnCoupLeger() {
        int leger = COUPS.auSol(EntreeJeu.POING_LEGER, false).frameData().dureeTotale();
        int fort = COUPS.auSol(EntreeJeu.POING_FORT, false).frameData().dureeTotale();
        appuyerUnTick(EntreeJeu.POING_FORT);

        jouerTicks(combattant, leger);
        assertInstanceOf(Attaque.class, combattant.etat(), "le poing léger serait fini");

        jouerTicks(combattant, fort - leger);
        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void deuxBoutonsAuMemeTickLePremierDeLaListeGagne() {
        // Ordre de CoupsNormaux.BOUTONS : poings (léger, moyen, fort), puis pieds
        appuyerUnTick(EntreeJeu.PIED_FORT, EntreeJeu.POING_MOYEN);

        assertSame(COUPS.auSol(EntreeJeu.POING_MOYEN, false), attaque().coup());
    }
}
