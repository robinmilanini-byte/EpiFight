// CombattantTest.java — issue #12
// Package : combat.combattant
// Rôle : tests de base : vie, touches, orientation, nouveau round
package combat.combattant;

import static combat.combattant.SourceModifiable.jouerTicks;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import combat.inputs.EntreeJeu;
import combat.inputs.EntreeRelative;
import java.util.EnumSet;
import org.junit.jupiter.api.Test;

class CombattantTest {

    /** Une source où aucune touche n'est appuyée. */
    private static final SourceEntrees AUCUNE_TOUCHE = () -> EnumSet.noneOf(EntreeJeu.class);

    private static final float X1 = Physique.X_DEPART_J1;

    @Test
    void unCombattantNeufEstDeboutAvecTouteSaVie() {
        // 1. Préparer : un combattant avec 1000 de vie
        Combattant combattant = new Combattant(1000, X1, AUCUNE_TOUCHE);

        // 2. Vérifier : son état est Debout, au sol, à sa place, vie au maximum
        assertInstanceOf(Debout.class, combattant.etat());
        assertEquals(1000, combattant.vie());
        assertEquals(1000, combattant.vieMax());
        assertEquals(X1, combattant.x());
        assertEquals(0f, combattant.y());
    }

    @Test
    void apresUnTickIlResteDebout() {
        Combattant combattant = new Combattant(1000, X1, AUCUNE_TOUCHE);

        jouerTicks(combattant, 1);

        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void apresNouveauRoundLaVieRevientAuMax() {
        // 1. Préparer : un combattant touché
        Combattant combattant = new Combattant(1000, X1, AUCUNE_TOUCHE);
        combattant.subirDegats(300);
        assertEquals(700, combattant.vie());

        // 2. Agir : nouveau round
        combattant.nouveauRound();

        // 3. Vérifier : vie au max
        assertEquals(1000, combattant.vie());
    }

    @Test
    void apresNouveauRoundIlRevientASaPlaceDebout() {
        SourceModifiable source = new SourceModifiable();
        Combattant combattant = new Combattant(1000, X1, source);
        source.appuyer(EntreeJeu.DROITE, EntreeJeu.HAUT);
        jouerTicks(combattant, 5);

        combattant.nouveauRound();

        assertEquals(X1, combattant.x());
        assertEquals(0f, combattant.y());
        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void apresLectureIlSaitQueDroiteEstAppuyee() {
        Combattant combattant = new Combattant(1000, X1, () -> EnumSet.of(EntreeJeu.DROITE));

        combattant.lireEntrees();

        assertTrue(combattant.appuie(EntreeJeu.DROITE));
        assertFalse(combattant.appuie(EntreeJeu.GAUCHE));
    }

    @Test
    void sansToucheRienNEstAppuye() {
        Combattant combattant = new Combattant(1000, X1, AUCUNE_TOUCHE);

        combattant.lireEntrees();

        assertFalse(combattant.appuie(EntreeJeu.DROITE));
    }

    @Test
    void uneToucheTenueNEstJusteAppuyeeQuAuPremierTick() {
        Combattant combattant = new Combattant(1000, X1, () -> EnumSet.of(EntreeJeu.POING_LEGER));

        combattant.lireEntrees();
        assertTrue(combattant.vientDAppuyer(EntreeJeu.POING_LEGER));
        combattant.tick(); // le tick joué « consomme » l'appui

        combattant.lireEntrees();
        assertFalse(combattant.vientDAppuyer(EntreeJeu.POING_LEGER));
        assertTrue(combattant.appuie(EntreeJeu.POING_LEGER));
    }

    @Test
    void unAppuiPendantLeGelEstGardeJusquAuTickSuivant() {
        // Pendant le gel (hitstop), le Match lit les touches mais ne joue pas les ticks
        SourceModifiable source = new SourceModifiable();
        Combattant combattant = new Combattant(1000, X1, source);
        combattant.lireEntrees();                  // gel, tick 1 : rien
        source.appuyer(EntreeJeu.POING_LEGER);
        combattant.lireEntrees();                  // gel, tick 2 : POING appuyé
        source.toutRelacher();
        combattant.lireEntrees();                  // gel, tick 3 : POING relâché

        // Fin du gel : le tick suivant voit encore l'appui
        combattant.lireEntrees();
        assertTrue(combattant.vientDAppuyer(EntreeJeu.POING_LEGER));
        combattant.tick();

        assertInstanceOf(Attaque.class, combattant.etat());
    }

    @Test
    void leJoueur1RegardeADroiteEtLeJoueur2AGauche() {
        Combattant j1 = new Combattant(1000, Physique.X_DEPART_J1, AUCUNE_TOUCHE);
        Combattant j2 = new Combattant(1000, Physique.X_DEPART_J2, AUCUNE_TOUCHE);

        assertTrue(j1.regardeVersDroite());
        assertFalse(j2.regardeVersDroite());
    }

    @Test
    void avantEtArriereDependentDuSensDuRegard() {
        // DROITE tenue : avant pour J1 (regarde à droite), arrière pour J2 (regarde à gauche)
        Combattant j1 = new Combattant(1000, Physique.X_DEPART_J1, () -> EnumSet.of(EntreeJeu.DROITE));
        Combattant j2 = new Combattant(1000, Physique.X_DEPART_J2, () -> EnumSet.of(EntreeJeu.DROITE));
        j1.lireEntrees();
        j2.lireEntrees();

        assertTrue(j1.appuie(EntreeRelative.AVANT));
        assertEquals(1, j1.directionRelative());
        assertTrue(j2.appuie(EntreeRelative.ARRIERE));
        assertEquals(-1, j2.directionRelative());
    }

    @Test
    void auSolIlSeRetourneVersLAdversaire() {
        Combattant combattant = new Combattant(1000, X1, AUCUNE_TOUCHE);

        combattant.regarderVers(X1 - 100);

        assertFalse(combattant.regardeVersDroite());
    }

    @Test
    void pendantUneAttaqueIlNeSeRetournePas() {
        Combattant combattant = new Combattant(1000, X1, () -> EnumSet.of(EntreeJeu.POING_LEGER));
        jouerTicks(combattant, 1);
        assertInstanceOf(Attaque.class, combattant.etat());

        combattant.regarderVers(X1 - 100);

        assertTrue(combattant.regardeVersDroite());
    }

    @Test
    void enFinDeMatchLeGagnantPrendLaPose() {
        Combattant combattant = new Combattant(1000, X1, AUCUNE_TOUCHE);

        combattant.gagner();
        jouerTicks(combattant, 10);

        assertInstanceOf(Victoire.class, combattant.etat());
    }

    @Test
    void laBoiteDeCorpsDependDeLEtat() {
        SourceModifiable source = new SourceModifiable();
        Combattant combattant = new Combattant(1000, X1, source);
        assertEquals(Physique.LARGEUR_CORPS, combattant.largeurCorps());
        assertEquals(Physique.HAUTEUR_DEBOUT, combattant.hauteurCorps());

        source.appuyer(EntreeJeu.BAS);
        jouerTicks(combattant, 1);
        assertEquals(Physique.HAUTEUR_ACCROUPI, combattant.hauteurCorps());

        source.toutRelacher();
        source.appuyer(EntreeJeu.HAUT);
        jouerTicks(combattant, 2);
        assertEquals(Physique.HAUTEUR_SAUT, combattant.hauteurCorps());
    }
}
