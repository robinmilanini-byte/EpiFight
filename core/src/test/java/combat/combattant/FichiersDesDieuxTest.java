// FichiersDesDieuxTest.java — issue #27
// Package : combat.combattant
// Rôle : vérifie que les vrais fichiers de assets/combattants/ se chargent sans erreur
package combat.combattant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Charge les fichiers de chaque dieu depuis le disque, comme le fera le jeu.
 *
 * <p>On ne compare pas les chiffres avec {@code CoupsNormaux.POSEIDON} : les fichiers
 * seront réglés pendant les tests de jeu (#21), et ce test ne doit pas casser à chaque
 * réglage. Il vérifie seulement qu'un fichier modifié reste lisible.</p>
 */
class FichiersDesDieuxTest {

    /** Les tests tournent depuis le dossier core/ : assets/ est un cran au-dessus. */
    private static final Path COMBATTANTS = Path.of("..", "assets", "combattants");

    /** Lit un fichier du dossier d'un dieu (Files.readString lit en UTF-8). */
    private static String lire(String dossier, String fichier) throws IOException {
        return Files.readString(COMBATTANTS.resolve(dossier).resolve(fichier));
    }

    // Pour ajouter un dieu : une ligne "dossier, Nom" de plus (par exemple "zeus, Zeus")
    @ParameterizedTest(name = "{0} se charge")
    @CsvSource({
        "poseidon, Poséidon",
        "zeus, Zeus",
    })
    void lesFichiersDuDieuSeChargent(String dossier, String nomAttendu) throws IOException {
        Combattant dieu = FabriqueCombattant.creer(
                lire(dossier, "fiche.properties"),
                lire(dossier, "coups.properties"),
                Physique.X_DEPART_J1, new SourceModifiable());

        assertEquals(nomAttendu, dieu.statistiques().nom());
        assertTrue(dieu.vie() > 0);
    }
}
