// DeplacementTest.java — issue #12
// Package : combat.combattant
// Rôle : tests des transitions au sol : debout, marche, accroupi, murs de l'arène ;
//        vitesses et vie propres à chaque dieu (#27)
package combat.combattant;

import static combat.combattant.SourceModifiable.jouerTicks;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import combat.coup.CoupsNormaux;
import combat.inputs.EntreeJeu;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DeplacementTest {

    private static final float X1 = Physique.X_DEPART_J1;

    private SourceModifiable source;
    private Combattant combattant;

    @BeforeEach
    void preparer() {
        // Joueur 1 : à gauche, il regarde à droite (DROITE = avant, GAUCHE = arrière)
        source = new SourceModifiable();
        combattant = new Combattant(1000, X1, source);
    }

    @Test
    void deboutAvecDroiteAppuyeeIlPasseEnMarche() {
        source.appuyer(EntreeJeu.DROITE);

        jouerTicks(combattant, 1);

        assertInstanceOf(Marche.class, combattant.etat());
    }

    @Test
    void deboutAvecGaucheAppuyeeIlPasseEnMarche() {
        source.appuyer(EntreeJeu.GAUCHE);

        jouerTicks(combattant, 1);

        assertInstanceOf(Marche.class, combattant.etat());
    }

    @Test
    void enMarcheSiToutEstRelacheIlRevientDebout() {
        source.appuyer(EntreeJeu.DROITE);
        jouerTicks(combattant, 2);
        source.relacher(EntreeJeu.DROITE);

        jouerTicks(combattant, 1);

        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void enMarcheAvantIlAvanceDe4PixelsParTick() {
        source.appuyer(EntreeJeu.DROITE);

        // tick 1 = Debout → Marche (sans bouger), puis 2 ticks de marche
        jouerTicks(combattant, 3);

        assertEquals(X1 + 2 * Physique.VITESSE_AVANT, combattant.x());
    }

    @Test
    void enMarcheArriereIlReculeDe3PixelsParTick() {
        source.appuyer(EntreeJeu.GAUCHE);

        jouerTicks(combattant, 3);

        assertEquals(X1 - 2 * Physique.VITESSE_ARRIERE, combattant.x());
    }

    // --- #27 : chaque dieu a ses propres statistiques ---

    /** Un dieu plus lent que Poséidon (chiffres du GDD pour Zeus : vie 900, marche avant 3,5). */
    private static final Statistiques ZEUS = new Statistiques("Zeus", 900, 3.5f, 2.5f);

    @Test
    void unDieuAvanceASaPropreVitesse() {
        Combattant zeus = new Combattant(ZEUS, X1, source, CoupsNormaux.POSEIDON);
        source.appuyer(EntreeJeu.DROITE);

        // tick 1 = Debout → Marche (sans bouger), puis 2 ticks de marche à 3,5
        jouerTicks(zeus, 3);

        assertEquals(X1 + 2 * 3.5f, zeus.x());
    }

    @Test
    void unDieuReculeASaPropreVitesse() {
        Combattant zeus = new Combattant(ZEUS, X1, source, CoupsNormaux.POSEIDON);
        source.appuyer(EntreeJeu.GAUCHE);

        jouerTicks(zeus, 3);

        assertEquals(X1 - 2 * 2.5f, zeus.x());
    }

    @Test
    void unDieuCommenceAvecLaVieDeSesStatistiques() {
        Combattant zeus = new Combattant(ZEUS, X1, source, CoupsNormaux.POSEIDON);

        assertEquals(ZEUS, zeus.statistiques());
        assertEquals(900, zeus.vieMax());
        assertEquals(900, zeus.vie());
    }

    @Test
    void lAncienConstructeurDonneLesStatistiquesDePoseidon() {
        // new Combattant(1000, X1, source) : les vitesses par défaut sont celles de Physique
        assertEquals(new Statistiques("Poséidon", 1000, Physique.VITESSE_AVANT, Physique.VITESSE_ARRIERE),
                combattant.statistiques());
    }

    @Test
    void leJoueur2AvanceVersLaGauche() {
        // Joueur 2 : il regarde à gauche, donc GAUCHE = avant (4 px/tick vers la gauche)
        Combattant j2 = new Combattant(1000, Physique.X_DEPART_J2, source);
        source.appuyer(EntreeJeu.GAUCHE);

        jouerTicks(j2, 3);

        assertEquals(Physique.X_DEPART_J2 - 2 * Physique.VITESSE_AVANT, j2.x());
    }

    @Test
    void avecDroiteEtGaucheEnsembleIlNeBougePas() {
        source.appuyer(EntreeJeu.DROITE, EntreeJeu.GAUCHE);

        jouerTicks(combattant, 3);

        assertEquals(X1, combattant.x());
        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void quandOnLacheLaDirectionIlRevientDebout() {
        source.appuyer(EntreeJeu.DROITE);
        jouerTicks(combattant, 3);
        float xAvantLacher = combattant.x();

        source.toutRelacher();
        jouerTicks(combattant, 1);

        assertInstanceOf(Debout.class, combattant.etat());
        assertEquals(xAvantLacher, combattant.x());
    }

    @Test
    void ilNeTraversePasLeMurDeGauche() {
        source.appuyer(EntreeJeu.GAUCHE);

        jouerTicks(combattant, 500);

        assertEquals(Physique.LARGEUR_CORPS / 2, combattant.x());
    }

    @Test
    void ilNeTraversePasLeMurDeDroite() {
        source.appuyer(EntreeJeu.DROITE);

        jouerTicks(combattant, 500);

        assertEquals(Physique.LARGEUR_ARENE - Physique.LARGEUR_CORPS / 2, combattant.x());
    }

    @Test
    void avecBasIlSAccroupitEtNeBougePlus() {
        source.appuyer(EntreeJeu.BAS, EntreeJeu.DROITE);

        jouerTicks(combattant, 10);

        assertInstanceOf(Accroupi.class, combattant.etat());
        assertEquals(X1, combattant.x());
    }

    @Test
    void enMarcheAvecBasIlSAccroupit() {
        source.appuyer(EntreeJeu.DROITE);
        jouerTicks(combattant, 3);

        source.appuyer(EntreeJeu.BAS);
        jouerTicks(combattant, 1);

        assertInstanceOf(Accroupi.class, combattant.etat());
    }

    @Test
    void quandOnLacheBasIlSeReleve() {
        source.appuyer(EntreeJeu.BAS);
        jouerTicks(combattant, 3);

        source.toutRelacher();
        jouerTicks(combattant, 1);

        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void quandOnLacheBasEnTenantUneDirectionIlRepartEnMarche() {
        source.appuyer(EntreeJeu.BAS, EntreeJeu.DROITE);
        jouerTicks(combattant, 3);

        source.relacher(EntreeJeu.BAS);
        jouerTicks(combattant, 1);

        assertInstanceOf(Marche.class, combattant.etat());
    }
}
