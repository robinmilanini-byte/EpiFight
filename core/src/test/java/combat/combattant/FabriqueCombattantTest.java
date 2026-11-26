// FabriqueCombattantTest.java — issue #27
// Package : combat.combattant
// Rôle : tests de la Fabrique : un dieu construit à partir du texte de ses fichiers
package combat.combattant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import combat.coup.CoupsNormaux;
import org.junit.jupiter.api.Test;

class FabriqueCombattantTest {

    /** Le contenu de fiche.properties pour Poséidon (voir docs/format-combattant.md). */
    private static final String FICHE_POSEIDON = """
            nom = Poséidon
            vie = 1000
            vitesse_avant = 4
            vitesse_arriere = 3
            """;

    // --- fiche.properties → Statistiques ---

    @Test
    void uneFicheValideDonneLesStatistiques() {
        Statistiques stats = FabriqueCombattant.lireStatistiques(FICHE_POSEIDON);

        assertEquals(new Statistiques("Poséidon", 1000, 4f, 3f), stats);
    }

    @Test
    void uneVitesseAVirguleEstLue() {
        // Le point, pas la virgule : 3.5 et non 3,5
        String fiche = FICHE_POSEIDON.replace("vitesse_avant = 4", "vitesse_avant = 3.5");

        Statistiques stats = FabriqueCombattant.lireStatistiques(fiche);

        assertEquals(3.5f, stats.vitesseAvant());
    }

    @Test
    void uneCleManquanteEstSignalee() {
        String fiche = FICHE_POSEIDON.replace("vie = 1000\n", "");

        IllegalArgumentException erreur = assertThrows(IllegalArgumentException.class,
                () -> FabriqueCombattant.lireStatistiques(fiche));

        assertTrue(erreur.getMessage().contains("vie"), erreur.getMessage());
    }

    @Test
    void unNombreIllisibleEstSignale() {
        String fiche = FICHE_POSEIDON.replace("vie = 1000", "vie = mille");

        IllegalArgumentException erreur = assertThrows(IllegalArgumentException.class,
                () -> FabriqueCombattant.lireStatistiques(fiche));

        assertTrue(erreur.getMessage().contains("vie"), erreur.getMessage());
    }

    @Test
    void uneVitesseIllisibleEstSignalee() {
        // La vitesse stockée en entier donne un entier, un décimal en float
        String fiche = FICHE_POSEIDON.replace("vitesse_avant = 4", "vitesse_avant = quatre");

        IllegalArgumentException erreur = assertThrows(IllegalArgumentException.class,
                () -> FabriqueCombattant.lireStatistiques(fiche));

        assertTrue(erreur.getMessage().contains("n'est pas un nombre"), erreur.getMessage());
    }

    @Test
    void uneVieAZeroEstRefusee() {
        // C'est le record Statistiques qui refuse : la Fabrique laisse passer son erreur
        String fiche = FICHE_POSEIDON.replace("vie = 1000", "vie = 0");

        assertThrows(IllegalArgumentException.class,
                () -> FabriqueCombattant.lireStatistiques(fiche));
    }

    // --- coups.properties → CoupsNormaux ---

    /** Le contenu de coups.properties pour Poséidon : les mêmes chiffres que CoupsNormaux.POSEIDON. */
    private static final String COUPS_POSEIDON = """
            #                    dém act réc dégâts hitstun blockstun hitstop recul hauteur  x  y  larg haut
            poing_leger.debout   = 4, 3, 8, 40, 14, 10, 6, 15, MILIEU, 30, 140, 50, 20
            poing_leger.accroupi = 5, 3, 9, 35, 13, 9, 6, 15, BAS, 30, 80, 50, 20
            poing_leger.saute    = 5, 6, 0, 50, 15, 11, 7, 15, HAUT, 20, 70, 50, 25
            poing_moyen.debout   = 6, 3, 12, 60, 16, 12, 7, 25, MILIEU, 30, 140, 60, 20
            poing_moyen.accroupi = 7, 3, 13, 55, 15, 11, 7, 25, BAS, 30, 80, 60, 20
            poing_moyen.saute    = 6, 6, 0, 65, 16, 12, 8, 25, HAUT, 20, 60, 60, 30
            poing_fort.debout    = 9, 4, 18, 90, 19, 15, 9, 35, MILIEU, 30, 130, 75, 30
            poing_fort.accroupi  = 10, 4, 20, 85, 18, 14, 9, 35, BAS, 30, 70, 70, 30
            poing_fort.saute     = 8, 6, 0, 85, 18, 14, 9, 35, HAUT, 20, 50, 70, 40
            pied_leger.debout    = 5, 3, 10, 45, 15, 11, 6, 15, MILIEU, 30, 70, 60, 20
            pied_leger.accroupi  = 5, 3, 11, 40, 14, 10, 6, 15, BAS, 30, 5, 65, 20
            pied_leger.saute     = 5, 6, 0, 55, 15, 11, 7, 15, HAUT, 20, 10, 60, 30
            pied_moyen.debout    = 8, 4, 16, 80, 18, 14, 9, 25, MILIEU, 30, 90, 75, 25
            pied_moyen.accroupi  = 9, 4, 20, 70, 17, 13, 8, 25, BAS, 30, 5, 80, 20
            pied_moyen.saute     = 7, 6, 0, 75, 17, 13, 8, 25, HAUT, 20, 0, 70, 35
            pied_fort.debout     = 11, 5, 22, 110, 21, 16, 10, 35, MILIEU, 30, 100, 90, 30
            pied_fort.accroupi   = 12, 5, 25, 100, 20, 15, 10, 35, BAS, 30, 5, 95, 25
            pied_fort.saute      = 9, 6, 0, 95, 19, 15, 10, 35, HAUT, 20, -10, 80, 40
            """;

    @Test
    void lesCoupsLusDansLeTexteSontCeuxDePoseidon() {
        // Le texte et le Java donnent exactement les mêmes 18 coups
        CoupsNormaux coups = FabriqueCombattant.lireCoups(COUPS_POSEIDON);

        assertEquals(CoupsNormaux.POSEIDON, coups);
    }

    @Test
    void unCoupManquantEstSignale() {
        String texte = COUPS_POSEIDON.replaceAll("pied_fort\\.saute .*\\n", "");

        IllegalArgumentException erreur = assertThrows(IllegalArgumentException.class,
                () -> FabriqueCombattant.lireCoups(texte));

        assertTrue(erreur.getMessage().contains("coups.properties"), erreur.getMessage());
        assertTrue(erreur.getMessage().contains("pied_fort.saute"), erreur.getMessage());
    }

    @Test
    void unCoupSansSes13ValeursEstSignale() {
        // On enlève les dégâts du poing léger debout : il reste 12 valeurs
        String texte = COUPS_POSEIDON.replace("= 4, 3, 8, 40,", "= 4, 3, 8,");

        IllegalArgumentException erreur = assertThrows(IllegalArgumentException.class,
                () -> FabriqueCombattant.lireCoups(texte));

        assertTrue(erreur.getMessage().contains("poing_leger.debout"), erreur.getMessage());
        assertTrue(erreur.getMessage().contains("12"), erreur.getMessage());
    }

    @Test
    void uneValeurIllisibleDansUnCoupEstSignalee() {
        String texte = COUPS_POSEIDON.replace("= 4, 3, 8, 40,", "= 4, 3, 8, quarante,");

        IllegalArgumentException erreur = assertThrows(IllegalArgumentException.class,
                () -> FabriqueCombattant.lireCoups(texte));

        assertTrue(erreur.getMessage().contains("poing_leger.debout"), erreur.getMessage());
        assertTrue(erreur.getMessage().contains("quarante"), erreur.getMessage());
    }

    @Test
    void uneHauteurInconnueEstSignalee() {
        String texte = COUPS_POSEIDON.replace("6, 15, MILIEU, 30, 140, 50", "6, 15, MILIEUX, 30, 140, 50");

        IllegalArgumentException erreur = assertThrows(IllegalArgumentException.class,
                () -> FabriqueCombattant.lireCoups(texte));

        assertTrue(erreur.getMessage().contains("poing_leger.debout"), erreur.getMessage());
        assertTrue(erreur.getMessage().contains("MILIEUX"), erreur.getMessage());
    }

    // --- creer : les deux fichiers → un Combattant ---

    @Test
    void creerDonneUnCombattantPretAJouer() {
        Combattant poseidon = FabriqueCombattant.creer(FICHE_POSEIDON, COUPS_POSEIDON,
                Physique.X_DEPART_J1, new SourceModifiable());

        assertEquals(new Statistiques("Poséidon", 1000, 4f, 3f), poseidon.statistiques());
        assertEquals(CoupsNormaux.POSEIDON, poseidon.coups());
        assertEquals(1000, poseidon.vie());
        assertEquals(Physique.X_DEPART_J1, poseidon.x());
    }

    @Test
    void creerSignaleUnFichierDeCoupsMalEcrit() {
        String coups = COUPS_POSEIDON.replace("6, 15, MILIEU, 30, 140, 50", "6, 15, MILIEUX, 30, 140, 50");

        IllegalArgumentException erreur = assertThrows(IllegalArgumentException.class,
                () -> FabriqueCombattant.creer(FICHE_POSEIDON, coups, Physique.X_DEPART_J1,
                        new SourceModifiable()));

        assertTrue(erreur.getMessage().contains("coups.properties"), erreur.getMessage());
    }

    @Test
    void lesErreursDeLaFicheNommentLeBonFichier() {
        String fiche = FICHE_POSEIDON.replace("vie = 1000\n", "");

        IllegalArgumentException erreur = assertThrows(IllegalArgumentException.class,
                () -> FabriqueCombattant.lireStatistiques(fiche));

        assertTrue(erreur.getMessage().contains("fiche.properties"), erreur.getMessage());
    }
}
