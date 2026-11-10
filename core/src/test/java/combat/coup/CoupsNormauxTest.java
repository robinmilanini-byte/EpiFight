// CoupsNormauxTest.java — issue #13
// Package : combat.coup
// Rôle : tests des coups normaux : 6 boutons × 3 postures, frame data de référence de Poséidon
package combat.coup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import combat.inputs.EntreeJeu;
import java.util.EnumMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class CoupsNormauxTest {

    private final CoupsNormaux coups = CoupsNormaux.POSEIDON;

    @Test
    void ilYASixBoutonsDAttaque() {
        assertEquals(6, CoupsNormaux.BOUTONS.size());
        assertTrue(CoupsNormaux.estUnBouton(EntreeJeu.POING_FORT));
        assertFalse(CoupsNormaux.estUnBouton(EntreeJeu.HAUT));
    }

    @ParameterizedTest
    @EnumSource(value = EntreeJeu.class, names = {
        "POING_LEGER", "POING_MOYEN", "POING_FORT", "PIED_LEGER", "PIED_MOYEN", "PIED_FORT"})
    void laPostureChoisitLeCoupDuBouton(EntreeJeu bouton) {
        CoupsDUnBouton troisCoups = coups.pour(bouton);

        assertSame(troisCoups.debout(), coups.auSol(bouton, false));
        assertSame(troisCoups.accroupi(), coups.auSol(bouton, true));
        assertSame(troisCoups.saute(), coups.enLAir(bouton));
    }

    @ParameterizedTest
    @EnumSource(value = EntreeJeu.class, names = {
        "POING_LEGER", "POING_MOYEN", "POING_FORT", "PIED_LEGER", "PIED_MOYEN", "PIED_FORT"})
    void lesHauteursSuiventLaPosture(EntreeJeu bouton) {
        assertEquals(Hauteur.MILIEU, coups.auSol(bouton, false).hauteur());
        assertEquals(Hauteur.BAS, coups.auSol(bouton, true).hauteur());
        assertEquals(Hauteur.HAUT, coups.enLAir(bouton).hauteur());
    }

    @Test
    void lePoingLegerDePoseidonSuitLeGdd() {
        // GDD § 5.3 « poing debout » : 4 / 3 / 8, 40 de dégâts, hitstun 14, blockstun 10, hitstop 6
        Coup poing = coups.auSol(EntreeJeu.POING_LEGER, false);

        assertEquals(new FrameData(4, 3, 8, 14, 10, 6), poing.frameData());
        assertEquals(40, poing.degats());
    }

    @Test
    void lePiedMoyenDePoseidonSuitLeGdd() {
        // GDD § 5.3 « pied debout » : 8 / 4 / 16, 80 de dégâts
        Coup pied = coups.auSol(EntreeJeu.PIED_MOYEN, false);

        assertEquals(new FrameData(8, 4, 16, 18, 14, 9), pied.frameData());
        assertEquals(80, pied.degats());
    }

    @Test
    void lesDureesTotalesDuGddSontGardees() {
        assertEquals(15, coups.auSol(EntreeJeu.POING_LEGER, false).frameData().dureeTotale());
        assertEquals(17, coups.auSol(EntreeJeu.POING_LEGER, true).frameData().dureeTotale());
        assertEquals(28, coups.auSol(EntreeJeu.PIED_MOYEN, false).frameData().dureeTotale());
        assertEquals(33, coups.auSol(EntreeJeu.PIED_MOYEN, true).frameData().dureeTotale());
    }

    @Test
    void plusLeCoupEstFortPlusIlEstLentEtPuissant() {
        for (boolean accroupi : new boolean[] {false, true}) {
            verifierLegerMoyenFort(coups.auSol(EntreeJeu.POING_LEGER, accroupi),
                    coups.auSol(EntreeJeu.POING_MOYEN, accroupi), coups.auSol(EntreeJeu.POING_FORT, accroupi));
            verifierLegerMoyenFort(coups.auSol(EntreeJeu.PIED_LEGER, accroupi),
                    coups.auSol(EntreeJeu.PIED_MOYEN, accroupi), coups.auSol(EntreeJeu.PIED_FORT, accroupi));
        }
    }

    private static void verifierLegerMoyenFort(Coup leger, Coup moyen, Coup fort) {
        assertTrue(leger.frameData().demarrage() < moyen.frameData().demarrage());
        assertTrue(moyen.frameData().demarrage() < fort.frameData().demarrage());
        assertTrue(leger.degats() < moyen.degats());
        assertTrue(moyen.degats() < fort.degats());
    }

    @Test
    void ilNeFautOublierAucunBouton() {
        Map<EntreeJeu, CoupsDUnBouton> incomplet = new EnumMap<>(coups.parBouton());
        incomplet.remove(EntreeJeu.PIED_FORT);

        assertThrows(IllegalArgumentException.class, () -> new CoupsNormaux(incomplet));
    }

    @Test
    void uneDirectionNEstPasUnBoutonDAttaque() {
        assertThrows(IllegalArgumentException.class, () -> coups.pour(EntreeJeu.HAUT));
    }

    @Test
    void lesCoupsNeChangentPlusUneFoisCrees() {
        Map<EntreeJeu, CoupsDUnBouton> parBouton = coups.parBouton();

        assertThrows(UnsupportedOperationException.class, () -> parBouton.remove(EntreeJeu.POING_LEGER));
    }
}
