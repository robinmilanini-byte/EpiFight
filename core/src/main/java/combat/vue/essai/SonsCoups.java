// SonsCoups.java — essai de l'issue #23 (sprites de Poséidon), en avance sur #39 (sons)
// Package : combat.vue.essai
// Rôle : les sons des coups : le vent du coup lancé, l'impact quand il touche, la garde
package combat.vue.essai;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Disposable;
import combat.inputs.EntreeJeu;

/**
 * Essai : les sons des coups, lus dans {@code assets/sons/coups/}.
 *
 * <ul>
 *   <li>{@code vent_coup.wav} : le vent du coup, à chaque coup lancé. Le même son pour tous, joué
 *       plus aigu pour un coup léger et plus grave pour un coup fort. Aussi, plus doux, quand le
 *       combattant s'accroupit ;</li>
 *   <li>{@code coup_leger.wav}, {@code coup_moyen.wav}, {@code coup_lourd.wav} : quand le coup
 *       touche, selon sa force (léger, moyen, fort) ;</li>
 *   <li>{@code garde.wav} : quand le coup est bloqué (son de remplacement, synthétisé : à
 *       remplacer par un vrai enregistrement, même nom) ;</li>
 *   <li>{@code saut.wav} : quand le combattant décolle.</li>
 * </ul>
 *
 * <p>Un fichier absent ne fait pas planter : ce son-là est simplement muet. Ce sont des
 * {@link Sound} et pas des Music : des sons courts, chargés en entier, qui partent tout de suite.</p>
 */
public class SonsCoups implements Disposable {

    /** La force d'un coup, d'après son bouton. */
    public enum Force {
        LEGER, MOYEN, FORT
    }

    private static final String DOSSIER = "sons/coups/";
    private static final float VOLUME_VENT = 0.7f;
    private static final float VOLUME_IMPACT = 0.9f;
    private static final float VOLUME_GARDE = 0.8f;
    private static final float VOLUME_SAUT = 0.7f;
    private static final float VOLUME_ACCROUPI = 0.5f;

    private final Sound vent;
    private final Sound impactLeger;
    private final Sound impactMoyen;
    private final Sound impactFort;
    private final Sound garde;
    private final Sound saut;

    /** Charge les sons présents dans le dossier. */
    public SonsCoups() {
        vent = charger("vent_coup.wav");
        impactLeger = charger("coup_leger.wav");
        impactMoyen = charger("coup_moyen.wav");
        impactFort = charger("coup_lourd.wav");
        garde = charger("garde.wav");
        saut = charger("saut.wav");
    }

    private static Sound charger(String nom) {
        FileHandle fichier = Gdx.files.internal(DOSSIER + nom);
        return fichier.exists() ? Gdx.audio.newSound(fichier) : null;
    }

    /**
     * La force d'un coup d'après son bouton.
     *
     * @param bouton le bouton (null : un coup sans bouton, comme le spécial, compte comme fort)
     * @return léger, moyen ou fort
     */
    public static Force force(EntreeJeu bouton) {
        if (bouton == null) {
            return Force.FORT;
        }
        return switch (bouton) {
            case POING_LEGER, PIED_LEGER -> Force.LEGER;
            case POING_MOYEN, PIED_MOYEN -> Force.MOYEN;
            default -> Force.FORT;
        };
    }

    /**
     * Un coup part : le vent du coup. La hauteur (pitch) change la vitesse de lecture : à 1,3 le
     * son est plus aigu et plus court, à 0,8 plus grave et plus long.
     *
     * @param force la force du coup
     */
    public void coupLance(Force force) {
        float hauteur = switch (force) {
            case LEGER -> 1.3f;
            case MOYEN -> 1.0f;
            case FORT -> 0.8f;
        };
        jouer(vent, VOLUME_VENT, hauteur);
    }

    /**
     * Le coup touche.
     *
     * @param force la force du coup
     */
    public void impact(Force force) {
        Sound son = switch (force) {
            case LEGER -> impactLeger;
            case MOYEN -> impactMoyen;
            case FORT -> impactFort;
        };
        jouer(son, VOLUME_IMPACT, 1f);
    }

    /** Le coup est bloqué. */
    public void garde() {
        jouer(garde, VOLUME_GARDE, 1f);
    }

    /** Le combattant s'accroupit : le vent du coup, plus doux et un peu plus grave. */
    public void accroupi() {
        jouer(vent, VOLUME_ACCROUPI, 0.9f);
    }

    /** Le combattant décolle. */
    public void saut() {
        jouer(saut, VOLUME_SAUT, 1f);
    }

    private static void jouer(Sound son, float volume, float hauteur) {
        if (son != null) {
            son.play(volume, hauteur, 0f);   // pan 0 : au milieu
        }
    }

    @Override
    public void dispose() {
        for (Sound son : new Sound[] {vent, impactLeger, impactMoyen, impactFort, garde, saut}) {
            if (son != null) {
                son.dispose();
            }
        }
    }
}
