// CoupsNormaux.java — issue #13
// Package : combat.coup
// Rôle : les coups normaux d'un combattant : 6 boutons × (debout, accroupi, sauté)
package combat.coup;

import combat.collision.Boite;
import combat.inputs.EntreeJeu;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Les coups normaux d'un combattant : 6 boutons (poing et pied, léger, moyen, fort), et pour
 * chacun un coup debout, accroupi et sauté, soit 18 coups.
 *
 * <p>Pour l'instant, tout le monde a ceux de Poséidon ({@link #POSEIDON}). La fabrique (#27)
 * les chargera depuis le dossier de chaque dieu.</p>
 *
 * @param parBouton les 3 coups de chacun des 6 boutons
 */
public record CoupsNormaux(Map<EntreeJeu, CoupsDUnBouton> parBouton) {

    /**
     * Les 6 boutons d'attaque, dans l'ordre de priorité si plusieurs sont appuyés au même tick.
     */
    public static final List<EntreeJeu> BOUTONS = List.of(
            EntreeJeu.POING_LEGER, EntreeJeu.POING_MOYEN, EntreeJeu.POING_FORT,
            EntreeJeu.PIED_LEGER, EntreeJeu.PIED_MOYEN, EntreeJeu.PIED_FORT);

    /**
     * Vérifie qu'il ne manque aucun bouton, puis garde une copie qui ne change plus.
     *
     * @param parBouton les 3 coups de chacun des 6 boutons
     * @throws IllegalArgumentException s'il manque un bouton
     */
    public CoupsNormaux {
        for (EntreeJeu bouton : BOUTONS) {
            if (!parBouton.containsKey(bouton)) {
                throw new IllegalArgumentException("Il manque les coups du bouton " + bouton);
            }
        }
        parBouton = Map.copyOf(parBouton);
    }

    /**
     * Indique si une touche est un bouton d'attaque.
     *
     * @param touche la touche abstraite
     * @return vrai pour les 6 boutons de poing et de pied
     */
    public static boolean estUnBouton(EntreeJeu touche) {
        return BOUTONS.contains(touche);
    }

    /**
     * Les 3 coups d'un bouton.
     *
     * @param bouton un des 6 boutons d'attaque
     * @return ses coups debout, accroupi et sauté
     * @throws IllegalArgumentException si la touche n'est pas un bouton d'attaque
     */
    public CoupsDUnBouton pour(EntreeJeu bouton) {
        CoupsDUnBouton coups = parBouton.get(bouton);
        if (coups == null) {
            throw new IllegalArgumentException("Pas un bouton d'attaque : " + bouton);
        }
        return coups;
    }

    /**
     * Le coup au sol pour ce bouton.
     *
     * @param bouton un des 6 boutons d'attaque
     * @param accroupi vrai si bas est tenu
     * @return le coup debout ou accroupi
     */
    public Coup auSol(EntreeJeu bouton, boolean accroupi) {
        return accroupi ? pour(bouton).accroupi() : pour(bouton).debout();
    }

    /**
     * Le coup en l'air pour ce bouton.
     *
     * @param bouton un des 6 boutons d'attaque
     * @return le coup sauté
     */
    public Coup enLAir(EntreeJeu bouton) {
        return pour(bouton).saute();
    }

    /**
     * Coups de référence de Poséidon, <em>provisoires</em>. Le GDD (§ 5.3) ne donne qu'un poing
     * et un pied : ils servent pour le poing léger et le pied moyen. Les 4 autres boutons
     * suivent la règle « léger = rapide et faible, fort = lent et puissant ». À remplacer par
     * les fiches de Robin (#5) et à régler en #21. Les coups sautés durent jusqu'à
     * l'atterrissage (récupération 0).
     */
    public static final CoupsNormaux POSEIDON = poseidon();

    private static CoupsNormaux poseidon() {
        Map<EntreeJeu, CoupsDUnBouton> coups = new EnumMap<>(EntreeJeu.class);
        //            dém act réc dégâts hitstun blockstun hitstop recul hauteur  hitbox (devant, au-dessus des pieds, largeur, hauteur)
        coups.put(EntreeJeu.POING_LEGER, new CoupsDUnBouton(
                coup(4, 3, 8, 40, 14, 10, 6, 15, Hauteur.MILIEU, new Boite(30, 140, 50, 20)),      // GDD : poing debout
                coup(5, 3, 9, 35, 13, 9, 6, 15, Hauteur.BAS, new Boite(30, 80, 50, 20)),          // GDD : poing accroupi
                coup(5, 6, 0, 50, 15, 11, 7, 15, Hauteur.HAUT, new Boite(20, 70, 50, 25))));      // GDD : poing sauté
        coups.put(EntreeJeu.POING_MOYEN, new CoupsDUnBouton(
                coup(6, 3, 12, 60, 16, 12, 7, 25, Hauteur.MILIEU, new Boite(30, 140, 60, 20)),
                coup(7, 3, 13, 55, 15, 11, 7, 25, Hauteur.BAS, new Boite(30, 80, 60, 20)),
                coup(6, 6, 0, 65, 16, 12, 8, 25, Hauteur.HAUT, new Boite(20, 60, 60, 30))));
        coups.put(EntreeJeu.POING_FORT, new CoupsDUnBouton(
                coup(9, 4, 18, 90, 19, 15, 9, 35, Hauteur.MILIEU, new Boite(30, 130, 75, 30)),
                coup(10, 4, 20, 85, 18, 14, 9, 35, Hauteur.BAS, new Boite(30, 70, 70, 30)),
                coup(8, 6, 0, 85, 18, 14, 9, 35, Hauteur.HAUT, new Boite(20, 50, 70, 40))));
        coups.put(EntreeJeu.PIED_LEGER, new CoupsDUnBouton(
                coup(5, 3, 10, 45, 15, 11, 6, 15, Hauteur.MILIEU, new Boite(30, 70, 60, 20)),
                coup(5, 3, 11, 40, 14, 10, 6, 15, Hauteur.BAS, new Boite(30, 5, 65, 20)),
                coup(5, 6, 0, 55, 15, 11, 7, 15, Hauteur.HAUT, new Boite(20, 10, 60, 30))));
        coups.put(EntreeJeu.PIED_MOYEN, new CoupsDUnBouton(
                coup(8, 4, 16, 80, 18, 14, 9, 25, Hauteur.MILIEU, new Boite(30, 90, 75, 25)),     // GDD : pied debout
                coup(9, 4, 20, 70, 17, 13, 8, 25, Hauteur.BAS, new Boite(30, 5, 80, 20)),        // GDD : pied accroupi
                coup(7, 6, 0, 75, 17, 13, 8, 25, Hauteur.HAUT, new Boite(20, 0, 70, 35))));      // GDD : pied sauté
        coups.put(EntreeJeu.PIED_FORT, new CoupsDUnBouton(
                coup(11, 5, 22, 110, 21, 16, 10, 35, Hauteur.MILIEU, new Boite(30, 100, 90, 30)),
                coup(12, 5, 25, 100, 20, 15, 10, 35, Hauteur.BAS, new Boite(30, 5, 95, 25)),
                coup(9, 6, 0, 95, 19, 15, 10, 35, Hauteur.HAUT, new Boite(20, -10, 80, 40))));
        return new CoupsNormaux(coups);
    }

    private static Coup coup(int demarrage, int actif, int recuperation, int degats, int hitstun,
            int blockstun, int hitstop, int recul, Hauteur hauteur, Boite hitbox) {
        return new Coup(new FrameData(demarrage, actif, recuperation, hitstun, blockstun, hitstop),
                degats, recul, hauteur, hitbox);
    }
}
