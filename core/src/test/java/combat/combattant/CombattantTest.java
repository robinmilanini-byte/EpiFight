// CombattantTest.java — issue #12
// Package : combat.combattant
// Rôle : tests de base : vie, touches, orientation, nouveau round
package combat.combattant;

import static combat.combattant.SourceModifiable.jouerTicks;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import combat.collision.Boite;
import combat.coup.CoupsNormaux;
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

    // --- Les boîtes du combattant dans le monde (#15) ---

    @Test
    void laHurtboxEstLeCorpsCentreSurX() {
        // 1. Préparer : joueur 1 en x = 650, debout au sol
        Combattant combattant = new Combattant(1000, X1, AUCUNE_TOUCHE);

        // 3. Vérifier : 80 de large centré sur 650 (de 610 à 690), 200 de haut
        assertEquals(new Boite(610, 0, 80, 200), combattant.hurtbox());
    }

    @Test
    void accroupiLaHurtboxEstPlusBasse() {
        SourceModifiable source = new SourceModifiable();
        Combattant combattant = new Combattant(1000, X1, source);

        source.appuyer(EntreeJeu.BAS);
        jouerTicks(combattant, 1);

        assertEquals(new Boite(610, 0, 80, Physique.HAUTEUR_ACCROUPI), combattant.hurtbox());
    }

    @Test
    void enLAirLaHurtboxMonteAvecLui() {
        SourceModifiable source = new SourceModifiable();
        Combattant combattant = new Combattant(1000, X1, source);
        source.appuyer(EntreeJeu.HAUT);
        jouerTicks(combattant, 5);

        Boite hurtbox = combattant.hurtbox();

        assertEquals(combattant.y(), hurtbox.y());
        assertTrue(hurtbox.y() > 0);
    }

    @Test
    void sansAttaqueIlNYAPasDeHitbox() {
        Combattant combattant = new Combattant(1000, X1, AUCUNE_TOUCHE);

        assertNull(combattant.hitboxActive());
    }

    @Test
    void pendantLeDemarrageIlNYAPasEncoreDeHitbox() {
        SourceModifiable source = new SourceModifiable();
        Combattant combattant = new Combattant(1000, X1, source);

        source.appuyer(EntreeJeu.POING_LEGER);
        jouerTicks(combattant, 1); // tick 1 du coup : démarrage

        assertNull(combattant.hitboxActive());
    }

    @Test
    void pendantLActifLaHitboxEstDevantLui() {
        SourceModifiable source = new SourceModifiable();
        Combattant combattant = new Combattant(1000, X1, source);
        source.appuyer(EntreeJeu.POING_LEGER);
        jouerTicks(combattant, 5); // tick 5 du coup : premier tick actif

        // Poing léger : 30 devant, 140 au-dessus des pieds, 50 × 20 ; J1 en 650 regarde à droite
        assertEquals(new Boite(680, 140, 50, 20), combattant.hitboxActive());
    }

    @Test
    void leJoueur2AUneHitboxEnMiroir() {
        SourceModifiable source = new SourceModifiable();
        Combattant j2 = new Combattant(1000, Physique.X_DEPART_J2, source);
        source.appuyer(EntreeJeu.POING_LEGER);
        jouerTicks(j2, 5);

        // J2 en 950 regarde à gauche : 950 − 30 − 50 = 870
        assertEquals(new Boite(870, 140, 50, 20), j2.hitboxActive());
    }

    @Test
    void apresAvoirToucheIlNYAPlusDeHitbox() {
        SourceModifiable source = new SourceModifiable();
        Combattant combattant = new Combattant(1000, X1, source);
        source.appuyer(EntreeJeu.POING_LEGER);
        jouerTicks(combattant, 5);

        ((Attaque) combattant.etat()).marquerTouche();

        // Le coup est encore actif, mais il a déjà servi
        assertNull(combattant.hitboxActive());
    }

    @Test
    void apresLActifIlNYAPlusDeHitbox() {
        SourceModifiable source = new SourceModifiable();
        Combattant combattant = new Combattant(1000, X1, source);
        source.appuyer(EntreeJeu.POING_LEGER);
        jouerTicks(combattant, 8); // tick 8 du coup : récupération

        assertNull(combattant.hitboxActive());
    }

    @Test
    void enLAirLaHitboxDuCoupSauteSuitLeSaut() {
        SourceModifiable source = new SourceModifiable();
        Combattant combattant = new Combattant(1000, X1, source);
        source.appuyer(EntreeJeu.HAUT);
        jouerTicks(combattant, 1);
        source.toutRelacher();
        source.appuyer(EntreeJeu.POING_LEGER); // tick 1 du poing sauté (démarrage 5)
        jouerTicks(combattant, 6);             // tick 6 : premier tick actif

        Boite attendue = CoupsNormaux.POSEIDON.enLAir(EntreeJeu.POING_LEGER).hitbox()
                .enMonde(combattant.x(), combattant.y(), true);
        assertEquals(attendue, combattant.hitboxActive());
    }
}
