// SonsEtEffets.java — issue #39
// Package : combat.vue
// Rôle : voix des amis, flash, tremblement d'écran
package combat.vue;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Disposable;
import combat.inputs.EntreeJeu;

/**
 * Les sons du combat : le « vent » du coup qui part, l'impact selon la force, garde,
 * saut, accroupissement. Les fichiers sont dans {@code assets/sons/coups/} ; un fichier
 * manquant affiche une erreur en console et le jeu continue en silence.
 *
 * <p>Le modèle n'appelle que les méthodes d'événement ({@code coupLance}, {@code impact}…)
 * : il ne connaît ni les fichiers, ni la lecture de LibGDX.</p>
 */
public class SonsEtEffets implements Disposable {

    /** La force d'un coup, qui choisit le son d'impact et la hauteur du vent. */
    public enum Force {
        /** Coup léger (poing léger, pied léger). */
        LEGER,
        /** Coup moyen (poing moyen, pied moyen). */
        MOYEN,
        /** Coup fort (poing fort, pied fort, K.O., spécial). */
        FORT
    }

    private static final String DOSSIER = "sons/coups/";
    private static final float VOLUME_VENT = 0.7f;
    private static final float VOLUME_IMPACT = 0.9f;
    private static final float VOLUME_GARDE = 0.8f;
    private static final float VOLUME_SAUT = 0.7f;
    private static final float VOLUME_ACCROUPI = 0.5f;
    private static final boolean DEBUG = false; 

    private final Sound vent;
    private final Sound impactLeger;
    private final Sound impactMoyen;
    private final Sound impactFort;
    private final Sound garde;
    private final Sound saut;

    /**
     * Charge les sons du jeu : les six fichiers d'{@code assets/sons/coups/}.
     * Un fichier absent est signalé dans la console, et le son correspondant ne jouera pas.
     */
    public SonsEtEffets() {
        vent = charger("vent_coup.wav");
        impactLeger = charger("coup_leger.wav");
        impactMoyen = charger("coup_moyen.wav");
        impactFort = charger("coup_lourd.wav");
        garde = charger("garde.wav");
        saut = charger("saut.wav");
    }

    private static Sound charger(String nom) {
        FileHandle fichier = Gdx.files.internal(DOSSIER + nom);
        if (!fichier.exists()) {
            Gdx.app.error("SONS", "INTROUVABLE : " + fichier.path()
                    + " (dossier de travail : " + System.getProperty("user.dir") + ")");
            return null;
        }
        Gdx.app.log("SONS", "chargé : " + fichier.path());
        return Gdx.audio.newSound(fichier);
    }

    /**
     * La force d'un coup selon son bouton.
     *
     * @param bouton le bouton du coup, ou {@code null} (un coup sans bouton, comme le spécial)
     * @return la force du coup (léger, moyen ou fort)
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
     * Le souffle d'un coup lancé, plus aigu quand le coup est rapide.
     *
     * @param force la force du coup lancé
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
     * Le choc d'un coup qui touche.
     *
     * @param force la force du coup qui touche
     */
    public void impact(Force force) {
        Sound son = switch (force) {
            case LEGER -> impactLeger;
            case MOYEN -> impactMoyen;
            case FORT -> impactFort;
        };
        jouer(son, VOLUME_IMPACT, 1f);
    }

    /** Le bruit de la garde levée. */
    public void garde() {
        jouer(garde, VOLUME_GARDE, 1f);
    }

    /** Le souffle bref de l'accroupissement. */
    public void accroupi() {
        jouer(vent, VOLUME_ACCROUPI, 0.9f);
    }

    /** Le bruit du saut. */
    public void saut() {
        jouer(saut, VOLUME_SAUT, 1f);
    }

    private static void jouer(Sound son, float volume, float hauteur) {
        if (son == null) {
            return;
        }
        long id = son.play(volume, hauteur, 0f);
        if (DEBUG) {
            Gdx.app.log("SONS", "play -> id " + id);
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