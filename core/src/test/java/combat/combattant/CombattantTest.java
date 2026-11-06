// CombattantTest.java — issue #12
// Package : combat.combattant
// Rôle : tests de la machine à états
package combat.combattant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import combat.inputs.EntreeJeu;
import java.util.EnumSet;
import org.junit.jupiter.api.Test;

class CombattantTest {

    /** Une source où aucune touche n'est appuyée. */
    private static final SourceEntrees AUCUNE_TOUCHE = () -> EnumSet.noneOf(EntreeJeu.class);

    @Test
    void unCombattantNeufEstDeboutAvecTouteSaVie() {
        // 1. Préparer : un combattant avec 1000 de vie
        Combattant combattant = new Combattant(1000, AUCUNE_TOUCHE);

        // 2. Vérifier : son état est Debout
        assertInstanceOf(Debout.class, combattant.etat());
        // et sa vie est au maximum (attendu d'abord, obtenu ensuite)
        assertEquals(1000, combattant.vie());
    }

    @Test
    void apresUnTickIlResteDebout() {
        // 1. Préparer
        Combattant combattant = new Combattant(1000, AUCUNE_TOUCHE);

        // 2. Agir : un tick
        combattant.tick();

        // 3. Vérifier : toujours Debout
        assertInstanceOf(Debout.class, combattant.etat());
    }

    @Test
    void apresNouveauRoundLaVieRevientAuMax() {
        // 1. Préparer : un combattant touché
        Combattant combattant = new Combattant(1000, AUCUNE_TOUCHE);
        combattant.subirDegats(300);
        assertEquals(700, combattant.vie());

        // 2. Agir : nouveau round
        combattant.nouveauRound();

        // 3. Vérifier : vie au max
        assertEquals(1000, combattant.vie());
    }

    @Test
    void apresLectureIlSaitQueDroiteEstAppuyee() {
        // 1. Préparer : une source où DROITE est appuyée
        Combattant combattant = new Combattant(1000, () -> EnumSet.of(EntreeJeu.DROITE));

        // 2. Agir : lire les touches
        combattant.lireEntrees();

        // 3. Vérifier
        assertTrue(combattant.appuie(EntreeJeu.DROITE));
        assertFalse(combattant.appuie(EntreeJeu.GAUCHE));
    }

    @Test
    void sansToucheRienNEstAppuye() {
        Combattant combattant = new Combattant(1000, AUCUNE_TOUCHE);

        combattant.lireEntrees();

        assertFalse(combattant.appuie(EntreeJeu.DROITE));
    }

    @Test
    void deboutAvecDroiteAppuyeeIlPasseEnMarche() {
        // 1. Préparer : une source où DROITE est appuyée
        Combattant combattant = new Combattant(1000, () -> EnumSet.of(EntreeJeu.DROITE));

        // 2. Agir : lire les touches, puis jouer un tick (ordre d'un tick)
        combattant.lireEntrees();
        combattant.tick();

        // 3. Vérifier : Debout → Marche
        assertInstanceOf(Marche.class, combattant.etat());
    }

    @Test
    void deboutAvecGaucheAppuyeeIlPasseEnMarche() {
        // 1. Préparer : une source où GAUCHE est appuyée
        Combattant combattant = new Combattant(1000, () -> EnumSet.of(EntreeJeu.GAUCHE));

        // 2. Agir
        combattant.lireEntrees();
        combattant.tick();

        // 3. Vérifier
        assertInstanceOf(Marche.class, combattant.etat());
    }

    @Test
    void unCombattantNeufEstEnXZero() {
        Combattant combattant = new Combattant(1000, AUCUNE_TOUCHE);

        assertEquals(0f, combattant.x());
    }

    @Test
    void enMarcheAvecDroiteIlAvanceDe4PixelsParTick() {
        // 1. Préparer : DROITE appuyée (il regarde à droite : c'est « avant »)
        Combattant combattant = new Combattant(1000, () -> EnumSet.of(EntreeJeu.DROITE));

        // 2. Agir : tick 1 = Debout → Marche (sans bouger), puis 2 ticks de marche
        jouerTicks(combattant, 3);

        // 3. Vérifier : 2 ticks × 4 px
        assertEquals(8f, combattant.x());
    }

    @Test
    void enMarcheAvecGaucheIlReculeDe3PixelsParTick() {
        Combattant combattant = new Combattant(1000, () -> EnumSet.of(EntreeJeu.GAUCHE));

        jouerTicks(combattant, 3);

        // 2 ticks × −3 px
        assertEquals(-6f, combattant.x());
    }

    @Test
    void avecDroiteEtGaucheEnsembleIlNeBougePas() {
        Combattant combattant =
                new Combattant(1000, () -> EnumSet.of(EntreeJeu.DROITE, EntreeJeu.GAUCHE));

        jouerTicks(combattant, 3);

        assertEquals(0f, combattant.x());
    }

    @Test
    void apresNouveauRoundIlRevientEnXZero() {
        Combattant combattant = new Combattant(1000, () -> EnumSet.of(EntreeJeu.DROITE));
        jouerTicks(combattant, 3);

        combattant.nouveauRound();

        assertEquals(0f, combattant.x());
    }

    /** Joue des ticks complets : lire les touches, puis faire réagir l'état. */
    private static void jouerTicks(Combattant combattant, int nombre) {
        for (int i = 0; i < nombre; i++) {
            combattant.lireEntrees();
            combattant.tick();
        }
    }
}
