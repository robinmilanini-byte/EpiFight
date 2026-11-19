// DashTest.java — issue #75
// Package : combat.combattant
// Rôle : tests du dash : double appui avant / arrière, délai, sens du regard, gel
package combat.combattant;

import static combat.combattant.SourceModifiable.jouerTicks;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import combat.inputs.EntreeJeu;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DashTest {

    private static final float X1 = Physique.X_DEPART_J1;
    private static final float X2 = Physique.X_DEPART_J2;

    private SourceModifiable source;
    private Combattant combattant;

    @BeforeEach
    void preparer() {
        // Joueur 1 : à gauche, il regarde à droite (DROITE = avant, GAUCHE = arrière)
        source = new SourceModifiable();
        combattant = new Combattant(1000, X1, source);
    }

    /** Un appui bref : la touche est tenue 1 tick, puis relâchée 1 tick (il ne bouge pas). */
    private void appuiBref(EntreeJeu touche) {
        source.appuyer(touche);
        jouerTicks(combattant, 1);
        source.relacher(touche);
        jouerTicks(combattant, 1);
    }

    /** Le second appui du double appui : la touche est tenue 1 tick, puis relâchée. */
    private void secondAppui(EntreeJeu touche) {
        source.appuyer(touche);
        jouerTicks(combattant, 1);
        source.relacher(touche);
    }

    @Test
    void doubleAppuiAvantLanceUnDashAvant() {
        appuiBref(EntreeJeu.DROITE);
        secondAppui(EntreeJeu.DROITE);

        Dash dash = assertInstanceOf(Dash.class, combattant.etat());
        assertTrue(dash.estAvant());
        assertEquals(Pose.DASH, dash.pose());
    }

    @Test
    void leDashAvantParcourtSaDistancePuisIlRevientDebout() {
        appuiBref(EntreeJeu.DROITE);
        secondAppui(EntreeJeu.DROITE);

        jouerTicks(combattant, Physique.DUREE_DASH_AVANT);

        assertEquals(X1 + Physique.DUREE_DASH_AVANT * Physique.VITESSE_DASH_AVANT, combattant.x());
        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void doubleAppuiArriereLanceUnDashArriere() {
        appuiBref(EntreeJeu.GAUCHE);
        secondAppui(EntreeJeu.GAUCHE);

        Dash dash = assertInstanceOf(Dash.class, combattant.etat());
        assertFalse(dash.estAvant());

        jouerTicks(combattant, Physique.DUREE_DASH_ARRIERE);

        assertEquals(X1 - Physique.DUREE_DASH_ARRIERE * Physique.VITESSE_DASH_ARRIERE, combattant.x());
        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void tourneVersLaGaucheLeDashAvantVaVersLaGauche() {
        // Joueur 2 : à droite, il regarde à gauche (GAUCHE = avant)
        combattant = new Combattant(1000, X2, source);

        appuiBref(EntreeJeu.GAUCHE);
        secondAppui(EntreeJeu.GAUCHE);

        assertTrue(assertInstanceOf(Dash.class, combattant.etat()).estAvant());
        jouerTicks(combattant, Physique.DUREE_DASH_AVANT);
        assertEquals(X2 - Physique.DUREE_DASH_AVANT * Physique.VITESSE_DASH_AVANT, combattant.x());
    }

    @Test
    void unSecondAppuiPileAuDelaiLanceEncoreLeDash() {
        // 1er appui au tick 1, relâché au tick 2 ; on attend jusqu'au tick 12 ; 2e appui au tick 13
        appuiBref(EntreeJeu.DROITE);
        jouerTicks(combattant, Physique.DELAI_DOUBLE_APPUI - 2);
        secondAppui(EntreeJeu.DROITE);

        assertInstanceOf(Dash.class, combattant.etat());
    }

    @Test
    void deuxAppuisTropEspacesNeFontQueMarcher() {
        appuiBref(EntreeJeu.DROITE);
        jouerTicks(combattant, Physique.DELAI_DOUBLE_APPUI - 1);
        secondAppui(EntreeJeu.DROITE);

        assertInstanceOf(Marche.class, combattant.etat());
    }

    @Test
    void uneAutreDirectionEntreLesDeuxAppuisAnnuleLeDash() {
        appuiBref(EntreeJeu.DROITE);
        appuiBref(EntreeJeu.GAUCHE);
        secondAppui(EntreeJeu.DROITE);

        assertInstanceOf(Marche.class, combattant.etat());
    }

    @Test
    void tenirAvantNeLancePasDeDash() {
        source.appuyer(EntreeJeu.DROITE);

        jouerTicks(combattant, 30);

        assertInstanceOf(Marche.class, combattant.etat());
    }

    @Test
    void accroupiIlNeDashePas() {
        source.appuyer(EntreeJeu.BAS);
        appuiBref(EntreeJeu.DROITE);
        secondAppui(EntreeJeu.DROITE);

        assertInstanceOf(Accroupi.class, combattant.etat());
    }

    @Test
    void unDoubleAppuiPendantLeGelNEstPasPerdu() {
        appuiBref(EntreeJeu.DROITE);

        // Gel (hitstop) : le moteur lit les touches mais ne joue pas les états
        source.appuyer(EntreeJeu.DROITE);
        combattant.lireEntrees();
        combattant.lireEntrees();
        // Fin du gel : le tick est joué
        combattant.lireEntrees();
        combattant.tick();

        assertInstanceOf(Dash.class, combattant.etat());
    }

    @Test
    void unTroisiemeAppuiNeRelancePasUnDashToutSeul() {
        appuiBref(EntreeJeu.DROITE);
        secondAppui(EntreeJeu.DROITE);
        jouerTicks(combattant, Physique.DUREE_DASH_AVANT);

        secondAppui(EntreeJeu.DROITE);

        assertInstanceOf(Marche.class, combattant.etat());
    }

    @Test
    void unNouveauRoundOublieLePremierAppui() {
        appuiBref(EntreeJeu.DROITE);
        combattant.nouveauRound();
        secondAppui(EntreeJeu.DROITE);

        assertInstanceOf(Marche.class, combattant.etat());
    }

    @Test
    void pendantLeDashIlNePeutNiSeGarderNiSeRetourner() {
        Dash dash = new Dash(1);

        assertFalse(dash.peutSeGarder());
        assertFalse(dash.peutSeRetourner());
    }

    @Test
    void unSensAutreQueUnOuMoinsUnEstRefuse() {
        assertThrows(IllegalArgumentException.class, () -> new Dash(0));
        assertThrows(IllegalArgumentException.class, () -> new Dash(2));
    }
}
