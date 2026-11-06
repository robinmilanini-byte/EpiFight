package combat.ui;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import combat.moteur.BouclePasFixe;
import combat.moteur.Match;
import combat.moteur.Participant;
import combat.combattant.Physique;

public class FightScreen implements Screen {

    private Match match;
    private BouclePasFixe bouclePasFixe;
    
    private OrthographicCamera camera;
    private Viewport viewport;
    private ShapeRenderer shapeRenderer;

    private SpriteBatch spriteBatch;
    private BitmapFont font;

    private static final float WORLD_WIDTH = 1600;
    private static final float WORLD_HEIGHT = 720;

    private static final float VIEWPORT_WIDTH = 1280f;
    private static final float VIEWPORT_HEIGHT = 720f;

    public FightScreen(Participant p1, Participant p2) {
        this.match = new Match(p1, p2);

        this.bouclePasFixe = new BouclePasFixe(() -> {
            match.tick();
        });
    }

    @Override
    public void show() {
        camera = new OrthographicCamera();
        viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        shapeRenderer = new ShapeRenderer();

        spriteBatch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(2.5f);
    }

    @Override
    public void render(float delta) {
        bouclePasFixe.avancer(delta);

        Gdx.gl.glClearColor(0.15f, 0.15f, 0.2f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        Participant j1 = match.getParticipant1();
        Participant j2 = match.getParticipant2();

        float targetX = (j1.x() + j2.x()) / 2f;

        float minCameraX = VIEWPORT_WIDTH / 2f;
        float maxCameraX = Physique.LARGEUR_ARENE - (VIEWPORT_WIDTH / 2f);
        
        camera.position.x = Math.max(minCameraX, Math.min(maxCameraX, targetX));
        camera.position.y = VIEWPORT_HEIGHT / 2f;
        camera.update();
        
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        
        // Sol
        shapeRenderer.setColor(0.3f, 0.3f, 0.3f, 1f);
        shapeRenderer.rect(0, 0, WORLD_WIDTH, 20);

        // Combattant 1 (Rouge)
        shapeRenderer.setColor(0.8f, 0.2f, 0.2f, 1f);
        shapeRenderer.rect(j1.x() - j1.largeurCorps() / 2f, j1.y(), j1.largeurCorps(), j1.hauteurCorps());

        // Combattant 2 (Bleu)
        shapeRenderer.setColor(0.2f, 0.2f, 0.8f, 1f);
        shapeRenderer.rect(j2.x() - j2.largeurCorps() / 2f, j2.y(), j2.largeurCorps(), j2.hauteurCorps());

        // Barres de vie (fond ou cadre optionnel, puis barres dynamiques)
        float barreMaxWidth = 400f;
        
        // J1 Vie
        shapeRenderer.setColor(0.2f, 0.8f, 0.2f, 1f);
        float vieJ1Width = barreMaxWidth * Math.max(0, (float) j1.vie() / j1.vieMax());
        shapeRenderer.rect(50, 640, vieJ1Width, 25);

        // J2 Vie
        float vieJ2Width = barreMaxWidth * Math.max(0, (float) j2.vie() / j2.vieMax());
        shapeRenderer.rect(WORLD_WIDTH - 50 - barreMaxWidth, 640, vieJ2Width, 25);
        
        shapeRenderer.end();

        // Rendu du texte (chrono)
        spriteBatch.setProjectionMatrix(camera.combined);
        spriteBatch.begin();

        String texteChrono = String.valueOf(match.secondesRestantes());
        font.draw(spriteBatch, texteChrono, WORLD_WIDTH / 2f - 20f, 675f);
        
        spriteBatch.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        shapeRenderer.dispose();
        spriteBatch.dispose();
        font.dispose();
    }
}