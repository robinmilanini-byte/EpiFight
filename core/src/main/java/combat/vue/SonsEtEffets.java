// SonsEtEffets.java — issue #39
// Package : combat.vue
// Rôle : voix des amis, flash, tremblement d'écran
package combat.vue;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Disposable;
import combat.inputs.EntreeJeu;

public class SonsEtEffets implements Disposable {

    public enum Force {
        LEGER, MOYEN, FORT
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

    public void coupLance(Force force) {
        float hauteur = switch (force) {
            case LEGER -> 1.3f;
            case MOYEN -> 1.0f;
            case FORT -> 0.8f;
        };
        jouer(vent, VOLUME_VENT, hauteur);
    }

    public void impact(Force force) {
        Sound son = switch (force) {
            case LEGER -> impactLeger;
            case MOYEN -> impactMoyen;
            case FORT -> impactFort;
        };
        jouer(son, VOLUME_IMPACT, 1f);
    }

    public void garde() {
        jouer(garde, VOLUME_GARDE, 1f);
    }

    public void accroupi() {
        jouer(vent, VOLUME_ACCROUPI, 0.9f);
    }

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