// CoupRecuTest.java — issue #12
// Package : combat.combattant
// Rôle : tests des coups reçus : garde, touché (hitstun), K.O.
package combat.combattant;

import static combat.combattant.SourceModifiable.jouerTicks;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import combat.inputs.EntreeJeu;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CoupRecuTest {

    private static final float X1 = Physique.X_DEPART_J1;

    // Le poing debout de référence (GDD § 5.3) : 40 de dégâts, 14 de hitstun, 10 de blockstun
    private static final int DEGATS = 40;
    private static final int HITSTUN = 14;
    private static final int BLOCKSTUN = 10;

    private SourceModifiable source;
    private Combattant combattant;

    @BeforeEach
    void preparer() {
        // Joueur 1 : il regarde à droite, donc GAUCHE = arrière
        source = new SourceModifiable();
        combattant = new Combattant(1000, X1, source);
    }

    /** Joue un tick avec les touches données (pour qu'il les « tienne » au moment du coup). */
    private void tenir(EntreeJeu... touches) {
        source.appuyer(touches);
        jouerTicks(combattant, 1);
    }

    private boolean recevoirUnPoing() {
        return combattant.subirCoup(DEGATS, HITSTUN, BLOCKSTUN);
    }

    @Test
    void sansGardeIlEstToucheEtPerdDeLaVie() {
        boolean bloque = recevoirUnPoing();

        assertFalse(bloque);
        assertEquals(1000 - DEGATS, combattant.vie());
        assertInstanceOf(Touche.class, combattant.etat());
    }

    @Test
    void apresLeHitstunIlRevientDebout() {
        recevoirUnPoing();

        jouerTicks(combattant, HITSTUN - 1);
        assertInstanceOf(Touche.class, combattant.etat());

        jouerTicks(combattant, 1);
        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void enHitstunIlNePeutPasAgir() {
        recevoirUnPoing();

        source.appuyer(EntreeJeu.DROITE, EntreeJeu.POING_LEGER);
        jouerTicks(combattant, HITSTUN - 1);

        assertInstanceOf(Touche.class, combattant.etat());
        assertEquals(X1, combattant.x());
    }

    @Test
    void enTenantArriereIlSeGardeSansPerdreDeVie() {
        tenir(EntreeJeu.GAUCHE);

        boolean bloque = recevoirUnPoing();

        assertTrue(bloque);
        assertEquals(1000, combattant.vie());
        Garde garde = assertInstanceOf(Garde.class, combattant.etat());
        assertFalse(garde.estAccroupi());
    }

    @Test
    void apresLeBlockstunIlRevientDebout() {
        tenir(EntreeJeu.GAUCHE);
        recevoirUnPoing();
        source.toutRelacher();

        jouerTicks(combattant, BLOCKSTUN - 1);
        assertInstanceOf(Garde.class, combattant.etat());

        jouerTicks(combattant, 1);
        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void enGardeIlPeutBloquerLeCoupSuivant() {
        tenir(EntreeJeu.GAUCHE);
        recevoirUnPoing();
        jouerTicks(combattant, 3);

        assertTrue(recevoirUnPoing());
        assertEquals(1000, combattant.vie());
    }

    @Test
    void enTenantAvantIlNeSeGardePas() {
        tenir(EntreeJeu.DROITE);

        assertFalse(recevoirUnPoing());
    }

    @Test
    void accroupiEnTenantBasArriereIlSeGardeAccroupi() {
        tenir(EntreeJeu.BAS, EntreeJeu.GAUCHE);

        assertTrue(recevoirUnPoing());

        Garde garde = assertInstanceOf(Garde.class, combattant.etat());
        assertTrue(garde.estAccroupi());
        assertEquals(Physique.HAUTEUR_ACCROUPI, combattant.hauteurCorps());

        // Bas toujours tenu à la fin du blockstun : il reste accroupi
        jouerTicks(combattant, BLOCKSTUN);
        assertInstanceOf(Accroupi.class, combattant.etat());
    }

    @Test
    void enLAirIlNePeutPasSeGarder() {
        tenir(EntreeJeu.HAUT);
        source.toutRelacher();
        source.appuyer(EntreeJeu.GAUCHE);
        jouerTicks(combattant, 10);

        assertFalse(recevoirUnPoing());
        assertInstanceOf(Touche.class, combattant.etat());
    }

    @Test
    void toucheEnLAirIlRetombeAvantDeSeRelever() {
        tenir(EntreeJeu.HAUT);
        source.toutRelacher();
        jouerTicks(combattant, 10);
        assertTrue(combattant.y() > 0);

        recevoirUnPoing();
        jouerTicks(combattant, HITSTUN);
        assertTrue(combattant.y() > 0, "le hitstun est fini, mais il est encore en l'air");
        assertInstanceOf(Touche.class, combattant.etat());

        jouerTicks(combattant, 40);
        assertEquals(0f, combattant.y());
        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void pendantSonAttaqueIlNePeutPasSeGarder() {
        tenir(EntreeJeu.POING_LEGER);
        source.appuyer(EntreeJeu.GAUCHE);
        jouerTicks(combattant, 1);

        assertFalse(recevoirUnPoing());
        assertInstanceOf(Touche.class, combattant.etat());
    }

    @Test
    void aZeroDeVieIlEstKO() {
        combattant.subirCoup(2000, HITSTUN, BLOCKSTUN);

        assertEquals(0, combattant.vie());
        assertInstanceOf(KO.class, combattant.etat());
        assertEquals(Physique.HAUTEUR_ALLONGE, combattant.hauteurCorps());
    }

    @Test
    void koIlNeFaitPlusRienEtNeRecoitPlusDeCoups() {
        combattant.subirCoup(2000, HITSTUN, BLOCKSTUN);

        source.appuyer(EntreeJeu.DROITE, EntreeJeu.POING_LEGER);
        jouerTicks(combattant, 30);
        recevoirUnPoing();

        assertInstanceOf(KO.class, combattant.etat());
        assertEquals(X1, combattant.x());
        assertEquals(0, combattant.vie());
    }

    @Test
    void koEnLAirIlRetombe() {
        tenir(EntreeJeu.HAUT);
        source.toutRelacher();
        jouerTicks(combattant, 10);

        combattant.subirCoup(2000, HITSTUN, BLOCKSTUN);
        jouerTicks(combattant, 60);

        assertEquals(0f, combattant.y());
        assertInstanceOf(KO.class, combattant.etat());
    }

    @Test
    void apresUnKOLeNouveauRoundLeRemetDebout() {
        combattant.subirCoup(2000, HITSTUN, BLOCKSTUN);

        combattant.nouveauRound();

        assertInstanceOf(Debout.class, combattant.etat());
        assertEquals(1000, combattant.vie());
    }
}
