package combat.inputs;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

public class MoveMatcherTest {

    private InputBuffer buffer;
    private MoveMatcher moveMatcher;

    @BeforeEach
    public void setUp() {
        buffer = new InputBuffer(30);
        
        moveMatcher = new MoveMatcher(
            Arrays.asList(EntreeRelative.BAS, EntreeRelative.AVANT, EntreeRelative.POING_LEGER),
            30
        );
    }

    @Test
    public void testQuartDeCercleRegardantADroite() {
        boolean regardeVersDroite = true;
        
        long temps = 10;
        buffer.enregistrerAppui(EntreeJeu.BAS, temps++);
        buffer.enregistrerAppui(EntreeJeu.DROITE, temps++);
        buffer.enregistrerAppui(EntreeJeu.POING_LEGER, temps++);

        boolean resultat = moveMatcher.verifier(buffer, regardeVersDroite, temps);
        assertTrue(resultat, "Le coup spécial devrait passer lorsque le joueur regarde à droite.");
    }

    @Test
    public void testQuartDeCercleRegardantAGauche() {
        boolean regardeVersDroite = false;
        
        long temps = 10;
        buffer.enregistrerAppui(EntreeJeu.BAS, temps++);
        buffer.enregistrerAppui(EntreeJeu.GAUCHE, temps++);
        buffer.enregistrerAppui(EntreeJeu.POING_LEGER, temps++);

        boolean resultat = moveMatcher.verifier(buffer, regardeVersDroite, temps);
        assertTrue(resultat, "Le coup spécial devrait passer lorsque le joueur regarde à gauche.");
    }

    @Test
    public void testEchecSiDelaiTropLong() {
        boolean regardeVersDroite = true;
        long temps = 10;
        
        buffer.enregistrerAppui(EntreeJeu.BAS, temps);
        temps += 35;
        buffer.enregistrerAppui(EntreeJeu.DROITE, temps++);
        buffer.enregistrerAppui(EntreeJeu.POING_LEGER, temps++);

        boolean resultat = moveMatcher.verifier(buffer, regardeVersDroite, temps);
        assertFalse(resultat, "Le coup ne doit pas passer si le délai entre les entrées est trop long.");
    }

    @Test
    public void testEchecSiMauvaisOrdre() {
        boolean regardeVersDroite = true;
        long temps = 10;
        
        buffer.enregistrerAppui(EntreeJeu.DROITE, temps++);
        buffer.enregistrerAppui(EntreeJeu.BAS, temps++);
        buffer.enregistrerAppui(EntreeJeu.POING_LEGER, temps++);

        boolean resultat = moveMatcher.verifier(buffer, regardeVersDroite, temps);
        assertFalse(resultat, "Le coup ne doit pas passer si l'ordre des entrées est incorrect.");
    }

    @Test
    public void testVidageBufferApresReconnaissance() {
        boolean regardeVersDroite = true;
        long temps = 10;
        
        buffer.enregistrerAppui(EntreeJeu.BAS, temps++);
        buffer.enregistrerAppui(EntreeJeu.DROITE, temps++);
        buffer.enregistrerAppui(EntreeJeu.POING_LEGER, temps++);

        boolean premierResultat = moveMatcher.verifier(buffer, regardeVersDroite, temps);
        assertTrue(premierResultat, "Le coup spécial doit passer.");

        boolean secondResultat = moveMatcher.verifier(buffer, regardeVersDroite, temps);
        assertFalse(secondResultat, "Le buffer doit être vidé après une reconnaissance réussie.");
        assertTrue(buffer.getBuffer().isEmpty(), "Le buffer interne doit être vide.");
    }
}