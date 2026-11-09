package combat.inputs;

import com.badlogic.gdx.Gdx;
import java.util.Arrays;

public class KeyboardInputHandler {

    private final InputBuffer bufferP1;
    private final InputBuffer bufferP2;

    private final MoveMatcher dashAvantP1 = new MoveMatcher(Arrays.asList(EntreeRelative.AVANT, EntreeRelative.AVANT), 12);
    private final MoveMatcher dashArriereP1 = new MoveMatcher(Arrays.asList(EntreeRelative.ARRIERE, EntreeRelative.ARRIERE), 12);

    private final MoveMatcher dashAvantP2 = new MoveMatcher(Arrays.asList(EntreeRelative.AVANT, EntreeRelative.AVANT), 12);
    private final MoveMatcher dashArriereP2 = new MoveMatcher(Arrays.asList(EntreeRelative.ARRIERE, EntreeRelative.ARRIERE), 12);

    public KeyboardInputHandler(InputBuffer bufferP1, InputBuffer bufferP2) {
        this.bufferP1 = bufferP1;
        this.bufferP2 = bufferP2;
    }

    public void pollInputs(long tempsActuel, boolean p1RegardeDroite, boolean p2RegardeDroite) {
        // Polling joueur 1
        if (Gdx.input.isKeyJustPressed(PlayerControls.P1_UP))    bufferP1.enregistrerAppui(EntreeJeu.HAUT, tempsActuel);
        if (Gdx.input.isKeyJustPressed(PlayerControls.P1_DOWN))  bufferP1.enregistrerAppui(EntreeJeu.BAS, tempsActuel);
        if (Gdx.input.isKeyJustPressed(PlayerControls.P1_LEFT))  bufferP1.enregistrerAppui(EntreeJeu.GAUCHE, tempsActuel);
        if (Gdx.input.isKeyJustPressed(PlayerControls.P1_RIGHT)) bufferP1.enregistrerAppui(EntreeJeu.DROITE, tempsActuel);

        if (Gdx.input.isKeyJustPressed(PlayerControls.P1_LP))    bufferP1.enregistrerAppui(EntreeJeu.POING_LEGER, tempsActuel);
        if (Gdx.input.isKeyJustPressed(PlayerControls.P1_MP))    bufferP1.enregistrerAppui(EntreeJeu.POING_MOYEN, tempsActuel);
        if (Gdx.input.isKeyJustPressed(PlayerControls.P1_HP))    bufferP1.enregistrerAppui(EntreeJeu.POING_FORT, tempsActuel);
        if (Gdx.input.isKeyJustPressed(PlayerControls.P1_LK))    bufferP1.enregistrerAppui(EntreeJeu.PIED_LEGER, tempsActuel);
        if (Gdx.input.isKeyJustPressed(PlayerControls.P1_MK))    bufferP1.enregistrerAppui(EntreeJeu.PIED_MOYEN, tempsActuel);
        if (Gdx.input.isKeyJustPressed(PlayerControls.P1_HK))    bufferP1.enregistrerAppui(EntreeJeu.PIED_FORT, tempsActuel);

        // Polling joueur 2
        if (Gdx.input.isKeyJustPressed(PlayerControls.P2_UP))    bufferP2.enregistrerAppui(EntreeJeu.HAUT, tempsActuel);
        if (Gdx.input.isKeyJustPressed(PlayerControls.P2_DOWN))  bufferP2.enregistrerAppui(EntreeJeu.BAS, tempsActuel);
        if (Gdx.input.isKeyJustPressed(PlayerControls.P2_LEFT))  bufferP2.enregistrerAppui(EntreeJeu.GAUCHE, tempsActuel);
        if (Gdx.input.isKeyJustPressed(PlayerControls.P2_RIGHT)) bufferP2.enregistrerAppui(EntreeJeu.DROITE, tempsActuel);

        if (Gdx.input.isKeyJustPressed(PlayerControls.P2_LP))    bufferP2.enregistrerAppui(EntreeJeu.POING_LEGER, tempsActuel);
        if (Gdx.input.isKeyJustPressed(PlayerControls.P2_MP))    bufferP2.enregistrerAppui(EntreeJeu.POING_MOYEN, tempsActuel);
        if (Gdx.input.isKeyJustPressed(PlayerControls.P2_HP))    bufferP2.enregistrerAppui(EntreeJeu.POING_FORT, tempsActuel);
        if (Gdx.input.isKeyJustPressed(PlayerControls.P2_LK))    bufferP2.enregistrerAppui(EntreeJeu.PIED_LEGER, tempsActuel);
        if (Gdx.input.isKeyJustPressed(PlayerControls.P2_MK))    bufferP2.enregistrerAppui(EntreeJeu.PIED_MOYEN, tempsActuel);
        if (Gdx.input.isKeyJustPressed(PlayerControls.P2_HK))    bufferP2.enregistrerAppui(EntreeJeu.PIED_FORT, tempsActuel);
    }

    // Verif dash
    public boolean verifierDashAvantP1(boolean regardeVersDroite, long tempsActuel) {
        return dashAvantP1.verifier(bufferP1, regardeVersDroite, tempsActuel);
    }

    public boolean verifierDashArriereP1(boolean regardeVersDroite, long tempsActuel) {
        return dashArriereP1.verifier(bufferP1, regardeVersDroite, tempsActuel);
    }

    public boolean verifierDashAvantP2(boolean regardeVersDroite, long tempsActuel) {
        return dashAvantP2.verifier(bufferP2, regardeVersDroite, tempsActuel);
    }

    public boolean verifierDashArriereP2(boolean regardeVersDroite, long tempsActuel) {
        return dashArriereP2.verifier(bufferP2, regardeVersDroite, tempsActuel);
    }

    // Verif projection
    public boolean verifierProjectionP1() {
        return Gdx.input.isKeyPressed(PlayerControls.P1_MP) 
            && Gdx.input.isKeyPressed(PlayerControls.P1_MK);
    }

    public boolean verifierProjectionP2() {
        return Gdx.input.isKeyPressed(PlayerControls.P2_MP) 
            && Gdx.input.isKeyPressed(PlayerControls.P2_MK);
    }
}