// SourceEntreesTest.java — issue #47
// Package : combat.combattant
// Rôle : tests de la réunion de sources (clavier + manette pour un même joueur)
package combat.combattant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import combat.inputs.EntreeJeu;
import java.util.EnumSet;
import org.junit.jupiter.api.Test;

class SourceEntreesTest {

    @Test
    void laReunionContientLesTouchesDesDeuxSources() {
        SourceModifiable clavier = new SourceModifiable();
        SourceModifiable manette = new SourceModifiable();
        SourceEntrees joueur = SourceEntrees.reunion(clavier, manette);

        clavier.appuyer(EntreeJeu.DROITE);
        manette.appuyer(EntreeJeu.POING_LEGER, EntreeJeu.DROITE);

        assertEquals(EnumSet.of(EntreeJeu.DROITE, EntreeJeu.POING_LEGER), joueur.touchesAppuyees());
    }

    @Test
    void laReunionSuitLesSourcesAChaqueAppel() {
        SourceModifiable clavier = new SourceModifiable();
        SourceModifiable manette = new SourceModifiable();
        SourceEntrees joueur = SourceEntrees.reunion(clavier, manette);

        assertTrue(joueur.touchesAppuyees().isEmpty());

        manette.appuyer(EntreeJeu.HAUT);
        assertEquals(EnumSet.of(EntreeJeu.HAUT), joueur.touchesAppuyees());

        manette.relacher(EntreeJeu.HAUT);
        assertTrue(joueur.touchesAppuyees().isEmpty());
    }

    @Test
    void unCombattantJoueAvecLaManetteCommeAuClavier() {
        SourceModifiable clavier = new SourceModifiable();
        SourceModifiable manette = new SourceModifiable();
        Combattant combattant = new Combattant(1000, Physique.X_DEPART_J1, SourceEntrees.reunion(clavier, manette));

        manette.appuyer(EntreeJeu.DROITE);
        SourceModifiable.jouerTicks(combattant, 1);

        assertTrue(combattant.etat() instanceof Marche);
    }
}
