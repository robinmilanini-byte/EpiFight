// FabriqueCombattantTest.java — issue #27
// Package : combat.combattant
// Rôle : tests de la Fabrique : un dieu construit à partir du texte de ses fichiers
package combat.combattant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
    void uneVieAZeroEstRefusee() {
        // C'est le record Statistiques qui refuse : la Fabrique laisse passer son erreur
        String fiche = FICHE_POSEIDON.replace("vie = 1000", "vie = 0");

        assertThrows(IllegalArgumentException.class,
                () -> FabriqueCombattant.lireStatistiques(fiche));
    }
}
