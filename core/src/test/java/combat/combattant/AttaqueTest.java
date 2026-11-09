// AttaqueTest.java — issue #12
// Package : combat.combattant
// Rôle : tests des attaques : durée, nouvel appui, accroupi, en l'air
package combat.combattant;

import static combat.combattant.SourceModifiable.jouerTicks;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import combat.inputs.EntreeJeu;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AttaqueTest {

    private static final float X1 = Physique.X_DEPART_J1;

    private SourceModifiable source;
    private Combattant combattant;

    @BeforeEach
    void preparer() {
        source = new SourceModifiable();
        combattant = new Combattant(1000, X1, source);
    }

    @Test
    void avecPoingIlAttaque() {
        source.appuyer(EntreeJeu.POING_LEGER);

        jouerTicks(combattant, 1);

        Attaque attaque = assertInstanceOf(Attaque.class, combattant.etat());
        assertEquals(EntreeJeu.POING_LEGER, attaque.bouton());
        assertFalse(attaque.estAccroupi());
    }

    @Test
    void lePoingDure15TicksPuisIlRevientDebout() {
        source.appuyer(EntreeJeu.POING_LEGER);
        jouerTicks(combattant, 1);
        source.toutRelacher();

        jouerTicks(combattant, Attaque.DUREE_POING - 1);
        assertInstanceOf(Attaque.class, combattant.etat());

        jouerTicks(combattant, 1);
        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void lePiedDurePlusLongtempsQueLePoing() {
        assertTrue(Attaque.DUREE_PIED > Attaque.DUREE_POING);
        source.appuyer(EntreeJeu.PIED_LEGER);
        jouerTicks(combattant, 1);

        jouerTicks(combattant, Attaque.DUREE_PIED - 1);
        assertInstanceOf(Attaque.class, combattant.etat());

        jouerTicks(combattant, 1);
        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void garderLeBoutonEnfonceNeRelancePasLeCoup() {
        source.appuyer(EntreeJeu.POING_LEGER);

        jouerTicks(combattant, Attaque.DUREE_POING + 10);

        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void pendantLAttaqueIlNeMarchePas() {
        source.appuyer(EntreeJeu.POING_LEGER);
        jouerTicks(combattant, 1);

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
    void accroupiIlFaitUnCoupAccroupiEtResteAccroupi() {
        source.appuyer(EntreeJeu.BAS);
        jouerTicks(combattant, 2);

        source.appuyer(EntreeJeu.PIED_LEGER);
        jouerTicks(combattant, 1);
        Attaque attaque = assertInstanceOf(Attaque.class, combattant.etat());
        assertTrue(attaque.estAccroupi());
        assertEquals(Physique.HAUTEUR_ACCROUPI, combattant.hauteurCorps());

        jouerTicks(combattant, Attaque.DUREE_PIED_ACCROUPI);
        assertInstanceOf(Accroupi.class, combattant.etat());
    }

    @Test
    void lesCoupsAccroupisOntLeurDuree() {
        assertEquals(Attaque.DUREE_POING_ACCROUPI, Attaque.dureeDe(EntreeJeu.POING_LEGER, true));
        assertEquals(Attaque.DUREE_PIED_ACCROUPI, Attaque.dureeDe(EntreeJeu.PIED_LEGER, true));
        assertEquals(Attaque.DUREE_PIED, Attaque.dureeDe(EntreeJeu.PIED_LEGER, false));
    }

    @Test
    void enLAirIlFaitUneAttaqueSauteeJusquALAtterrissage() {
        source.appuyer(EntreeJeu.HAUT, EntreeJeu.DROITE);
        jouerTicks(combattant, 1);
        source.toutRelacher();
        jouerTicks(combattant, 5);

        source.appuyer(EntreeJeu.PIED_LEGER);
        jouerTicks(combattant, 1);
        AttaqueSautee attaque = assertInstanceOf(AttaqueSautee.class, combattant.etat());
        assertEquals(EntreeJeu.PIED_LEGER, attaque.bouton());
        assertEquals(Physique.HAUTEUR_SAUT, combattant.hauteurCorps());

        // Elle garde la trajectoire du saut avant et dure jusqu'au sol :
        // 39 ticks de vol en tout, 6 déjà faits (5 en Saut + celui où il frappe), il en reste 33
        source.toutRelacher();
        jouerTicks(combattant, 32);
        assertInstanceOf(AttaqueSautee.class, combattant.etat());
        jouerTicks(combattant, 1);
        assertInstanceOf(Debout.class, combattant.etat());
        assertEquals(X1 + 39 * Physique.VITESSE_SAUT_HORIZONTALE, combattant.x(), 0.001f);
    }

    @Test
    void enLAirAvecPoingIlFaitUnPoingSaute() {
        source.appuyer(EntreeJeu.HAUT);
        jouerTicks(combattant, 1);
        source.toutRelacher();

        source.appuyer(EntreeJeu.POING_LEGER);
        jouerTicks(combattant, 1);

        AttaqueSautee attaque = assertInstanceOf(AttaqueSautee.class, combattant.etat());
        assertEquals(EntreeJeu.POING_LEGER, attaque.bouton());
    }
}
