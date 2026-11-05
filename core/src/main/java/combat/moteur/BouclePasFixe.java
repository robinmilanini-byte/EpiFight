// BouclePasFixe.java — issue #11
// Package : combat.moteur
// Rôle : boucle à pas fixe, 60 ticks par seconde, indépendante de l'affichage
package combat.moteur;

import java.util.Objects;

/**
 * Boucle à pas fixe : transforme le temps réel des images en ticks de 1/60 s.
 *
 * <p>À chaque image, la vue donne le temps écoulé ({@code delta}). Il va dans une « tirelire ».
 * Tant qu'elle contient au moins un tick, on fait avancer le modèle d'un tick. Le reste attend
 * l'image suivante. Le modèle avance ainsi toujours du même pas, quelle que soit la vitesse de
 * l'écran.</p>
 *
 * <p>La tirelire compte en entiers (un million d'unités par tick) et non en {@code float} :
 * additionner soixante fois {@code 1/60f} ne donne pas exactement 1, et on perdrait des ticks.</p>
 */
public class BouclePasFixe {

    /**
     * Plus grand delta pris en compte, en secondes (15 ticks). Après un gel de la machine, le
     * jeu perd ce temps au lieu de tout rattraper d'un coup (spirale de la mort).
     */
    public static final float DELTA_MAX = 0.25f;

    private static final long UNITES_PAR_TICK = 1_000_000L;
    private static final long UNITES_PAR_SECONDE = UNITES_PAR_TICK * Chrono.TICKS_PAR_SECONDE;

    private final Runnable tick;
    private long tirelire;

    /**
     * Crée une boucle à la tirelire vide.
     *
     * @param tick ce qu'il faut faire à chaque tick (en général, {@code match::tick})
     */
    public BouclePasFixe(Runnable tick) {
        this.tick = Objects.requireNonNull(tick, "tick");
    }

    /**
     * Ajoute le temps d'une image et fait tous les ticks qu'il permet.
     *
     * @param delta temps écoulé depuis l'image précédente, en secondes ; plafonné à
     *     {@link #DELTA_MAX}, ignoré s'il est nul, négatif ou invalide
     * @return le nombre de ticks faits pendant cet appel
     */
    public int avancer(float delta) {
        if (!(delta > 0f)) {
            return 0;
        }
        float borne = Math.min(delta, DELTA_MAX);
        tirelire += Math.round((double) borne * UNITES_PAR_SECONDE);

        int faits = 0;
        while (tirelire >= UNITES_PAR_TICK) {
            tirelire -= UNITES_PAR_TICK;
            tick.run();
            faits++;
        }
        return faits;
    }
}
