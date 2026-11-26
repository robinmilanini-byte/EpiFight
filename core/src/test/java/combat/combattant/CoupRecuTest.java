// CoupRecuTest.java — issue #12, #13
// Package : combat.combattant
// Rôle : tests des coups reçus : garde haute / basse, touché (hitstun), recul, K.O.
package combat.combattant;

import static combat.combattant.SourceModifiable.jouerTicks;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import combat.collision.Boite;
import combat.coup.Coup;
import combat.coup.CoupsNormaux;
import combat.coup.FrameData;
import combat.coup.Hauteur;
import combat.inputs.EntreeJeu;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CoupRecuTest {

    private static final float X1 = Physique.X_DEPART_J1;

    // Coups de référence de Poséidon (GDD § 5.3)
    private static final Coup POING = CoupsNormaux.POSEIDON.auSol(EntreeJeu.POING_LEGER, false);               // milieu
    private static final Coup PIED_ACCROUPI = CoupsNormaux.POSEIDON.auSol(EntreeJeu.PIED_MOYEN, true); // bas
    private static final Coup POING_SAUTE = CoupsNormaux.POSEIDON.enLAir(EntreeJeu.POING_LEGER);     // haut

    /** Un coup qui met K.O. d'un seul coup. */
    private static final Coup COUP_FATAL =
            new Coup(new FrameData(1, 1, 1, 14, 10, 6), 2000, 0, Hauteur.MILIEU, new Boite(30, 140, 50, 20));

    private SourceModifiable source;
    private Combattant combattant;
    private Combattant attaquant;

    @BeforeEach
    void preparer() {
        // Celui qui reçoit : joueur 1, à gauche, il regarde à droite (GAUCHE = arrière)
        source = new SourceModifiable();
        combattant = new Combattant(1000, X1, source);
        // Celui qui frappe : joueur 2, à droite, il regarde à gauche (il pousse vers la gauche)
        attaquant = new Combattant(1000, Physique.X_DEPART_J2, new SourceModifiable());
    }

    /** Joue un tick avec les touches données (pour qu'il les « tienne » au moment du coup). */
    private void tenir(EntreeJeu... touches) {
        source.appuyer(touches);
        jouerTicks(combattant, 1);
    }

    private boolean recevoir(Coup coup) {
        return combattant.subirCoup(coup, attaquant);
    }

    // --- Touché ---

    @Test
    void sansGardeIlEstToucheEtPerdLesDegatsDuCoup() {
        boolean bloque = recevoir(POING);

        assertFalse(bloque);
        assertEquals(1000 - POING.degats(), combattant.vie());
        assertInstanceOf(Touche.class, combattant.etat());
    }

    @Test
    void leHitstunVientDuCoup() {
        int hitstun = POING.frameData().hitstun(); // 14
        recevoir(POING);

        jouerTicks(combattant, hitstun - 1);
        assertInstanceOf(Touche.class, combattant.etat());

        jouerTicks(combattant, 1);
        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void enHitstunIlNePeutPasAgir() {
        recevoir(POING);
        float xApresRecul = combattant.x();

        source.appuyer(EntreeJeu.DROITE, EntreeJeu.POING_LEGER);
        jouerTicks(combattant, POING.frameData().hitstun() - 1);

        assertInstanceOf(Touche.class, combattant.etat());
        assertEquals(xApresRecul, combattant.x());
    }

    // --- Garde haute / basse (GDD § 5.4) ---

    @Test
    void enTenantArriereIlBloqueUnCoupMilieuSansPerdreDeVie() {
        tenir(EntreeJeu.GAUCHE);

        boolean bloque = recevoir(POING);

        assertTrue(bloque);
        assertEquals(1000, combattant.vie());
        Garde garde = assertInstanceOf(Garde.class, combattant.etat());
        assertFalse(garde.estAccroupi());
    }

    @Test
    void leBlockstunVientDuCoup() {
        int blockstun = POING.frameData().blockstun(); // 10
        tenir(EntreeJeu.GAUCHE);
        recevoir(POING);
        source.toutRelacher();

        jouerTicks(combattant, blockstun - 1);
        assertInstanceOf(Garde.class, combattant.etat());

        jouerTicks(combattant, 1);
        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void laGardeDeboutBloqueUnCoupSaute() {
        tenir(EntreeJeu.GAUCHE);

        assertTrue(recevoir(POING_SAUTE));
    }

    @Test
    void laGardeDeboutSeFaitToucherParUnCoupBas() {
        tenir(EntreeJeu.GAUCHE);

        assertFalse(recevoir(PIED_ACCROUPI));
        assertEquals(1000 - PIED_ACCROUPI.degats(), combattant.vie());
        assertInstanceOf(Touche.class, combattant.etat());
    }

    @Test
    void laGardeAccroupieBloqueUnCoupBas() {
        tenir(EntreeJeu.BAS, EntreeJeu.GAUCHE);

        assertTrue(recevoir(PIED_ACCROUPI));

        Garde garde = assertInstanceOf(Garde.class, combattant.etat());
        assertTrue(garde.estAccroupi());
        assertEquals(Physique.HAUTEUR_ACCROUPI, combattant.hauteurCorps());

        // Bas toujours tenu à la fin du blockstun : il reste accroupi
        jouerTicks(combattant, PIED_ACCROUPI.frameData().blockstun());
        assertInstanceOf(Accroupi.class, combattant.etat());
    }

    @Test
    void laGardeAccroupieRelacheeSeRemetDebout() {
        // Idem, mais on relâche bas-arrière pendant le blockstun : il se relève
        tenir(EntreeJeu.BAS, EntreeJeu.GAUCHE);
        recevoir(PIED_ACCROUPI);
        source.toutRelacher();

        jouerTicks(combattant, PIED_ACCROUPI.frameData().blockstun());

        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void laGardeAccroupieSeFaitToucherParUnCoupSaute() {
        tenir(EntreeJeu.BAS, EntreeJeu.GAUCHE);

        assertFalse(recevoir(POING_SAUTE));
        assertInstanceOf(Touche.class, combattant.etat());
    }

    @Test
    void enGardeIlPeutBloquerLeCoupSuivant() {
        tenir(EntreeJeu.GAUCHE);
        recevoir(POING);
        jouerTicks(combattant, 3);

        assertTrue(recevoir(POING));
        assertEquals(1000, combattant.vie());
    }

    @Test
    void enTenantAvantIlNeSeGardePas() {
        tenir(EntreeJeu.DROITE);

        assertFalse(recevoir(POING));
    }

    @Test
    void enLAirIlNePeutPasSeGarder() {
        tenir(EntreeJeu.HAUT);
        source.toutRelacher();
        source.appuyer(EntreeJeu.GAUCHE);
        jouerTicks(combattant, 10);

        assertFalse(recevoir(POING));
        assertInstanceOf(Touche.class, combattant.etat());
    }

    @Test
    void pendantSonAttaqueIlNePeutPasSeGarder() {
        tenir(EntreeJeu.POING_LEGER);
        source.appuyer(EntreeJeu.GAUCHE);
        jouerTicks(combattant, 1);

        assertFalse(recevoir(POING));
        assertInstanceOf(Touche.class, combattant.etat());
    }

    // --- Recul ---

    @Test
    void toucheIlEstRepousseDansLeSensOuRegardeLAttaquant() {
        // L'attaquant regarde à gauche : il pousse vers la gauche
        recevoir(POING);

        assertEquals(X1 - POING.recul(), combattant.x());
    }

    @Test
    void enGardeIlEstAussiRepousse() {
        tenir(EntreeJeu.GAUCHE);

        recevoir(POING);

        assertEquals(X1 - POING.recul(), combattant.x());
    }

    @Test
    void unAttaquantQuiRegardeADroitePousseVersLaDroite() {
        Combattant aGauche = new Combattant(1000, 300, new SourceModifiable());
        assertTrue(aGauche.regardeVersDroite());

        combattant.subirCoup(POING, aGauche);

        assertEquals(X1 + POING.recul(), combattant.x());
    }

    @Test
    void contreLeMurLeReculNeLeFaitPasSortir() {
        // Il recule jusqu'au mur de gauche
        source.appuyer(EntreeJeu.GAUCHE);
        jouerTicks(combattant, 500);
        source.toutRelacher();
        float mur = Physique.LARGEUR_CORPS / 2;
        assertEquals(mur, combattant.x());

        recevoir(POING);

        assertEquals(mur, combattant.x());
    }

    // --- Touché en l'air, K.O. ---

    @Test
    void toucheEnLAirIlRetombeAvantDeSeRelever() {
        tenir(EntreeJeu.HAUT);
        source.toutRelacher();
        jouerTicks(combattant, 10);
        assertTrue(combattant.y() > 0);

        recevoir(POING);
        jouerTicks(combattant, POING.frameData().hitstun());
        assertTrue(combattant.y() > 0, "le hitstun est fini, mais il est encore en l'air");
        assertInstanceOf(Touche.class, combattant.etat());

        jouerTicks(combattant, 40);
        assertEquals(0f, combattant.y());
        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void aZeroDeVieIlEstKO() {
        recevoir(COUP_FATAL);

        assertEquals(0, combattant.vie());
        assertInstanceOf(KO.class, combattant.etat());
        assertEquals(Physique.HAUTEUR_ALLONGE, combattant.hauteurCorps());
    }

    @Test
    void koIlNeFaitPlusRienEtNeRecoitPlusDeCoups() {
        recevoir(COUP_FATAL);
        float xAuKO = combattant.x();

        source.appuyer(EntreeJeu.DROITE, EntreeJeu.POING_LEGER);
        jouerTicks(combattant, 30);
        boolean bloque = recevoir(POING);

        assertFalse(bloque);
        assertInstanceOf(KO.class, combattant.etat());
        assertEquals(xAuKO, combattant.x());
        assertEquals(0, combattant.vie());
    }

    @Test
    void koEnLAirIlRetombe() {
        tenir(EntreeJeu.HAUT);
        source.toutRelacher();
        jouerTicks(combattant, 10);

        recevoir(COUP_FATAL);
        jouerTicks(combattant, 60);

        assertEquals(0f, combattant.y());
        assertInstanceOf(KO.class, combattant.etat());
    }

    @Test
    void apresUnKOLeNouveauRoundLeRemetDebout() {
        recevoir(COUP_FATAL);

        combattant.nouveauRound();

        assertInstanceOf(Debout.class, combattant.etat());
        assertEquals(1000, combattant.vie());
    }
}
