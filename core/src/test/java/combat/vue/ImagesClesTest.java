package combat.vue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class ImagesClesTest {

    @Test
    void unNumeroDuFichierCompteAPartirDeUn() {
        ImagesCles cles = ImagesCles.lire("impact.poing_leger = 5");
        assertEquals(4, cles.indice("impact.poing_leger", 8));
    }

    @Test
    void uneCleAbsenteGardeLaValeurParDefaut() {
        ImagesCles cles = ImagesCles.lire("impact.poing_leger = 5");
        assertEquals(6, cles.indice("impact.pied_fort", 6));
        assertEquals(3, ImagesCles.parDefaut().indice("touche.bas", 3));
    }

    @Test
    void unNumeroIllisibleEstRefuse() {
        ImagesCles cles = ImagesCles.lire("touche.bas = deux");
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> cles.indice("touche.bas", 3));
        assertTrue(e.getMessage().contains("touche.bas"));
    }

    @Test
    void unNumeroHorsDeLaPlancheEstRefuse() {
        assertThrows(IllegalArgumentException.class, () -> ImagesCles.lire("touche.bas = 0").indice("touche.bas", 3));
        assertThrows(IllegalArgumentException.class, () -> ImagesCles.lire("touche.bas = 10").indice("touche.bas", 3));
    }

    @Test
    void leFichierDeZeusSeLit() throws IOException {
        // Les tests tournent depuis le dossier core/ : les assets sont un cran au-dessus
        String texte = Files.readString(Path.of("../assets/combattants/zeus/animations.properties"), StandardCharsets.UTF_8);
        ImagesCles cles = ImagesCles.lire(texte);
        assertEquals(4, cles.indice("impact.poing_leger", 8));
        assertEquals(5, cles.indice("impact.poing_fort", 6));
        assertEquals(4, cles.indice("impact.pied_fort", 5));
        assertEquals(1, cles.indice("touche.poing", 2));
    }
}
