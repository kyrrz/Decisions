package com.svalero.decisions.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.svalero.decisions.Decisions;
import com.svalero.decisions.manager.AudioManager;
import com.svalero.decisions.manager.ResourceManager;
import com.svalero.decisions.util.Constants;

public class MainMenuScreen implements Screen {

    private final Decisions      game;
    private final SpriteBatch  batch;
    private final ShapeRenderer shape;
    private float              timer;

    public MainMenuScreen(Decisions game) {
        this.game  = game;
        this.batch = new SpriteBatch();
        this.shape = new ShapeRenderer();
        ResourceManager.getInstance().loadAll();
        AudioManager.getInstance().load();
    }

    @Override
    public void render(float delta) {
        timer += delta;

        Gdx.gl.glClearColor(0.02f, 0f, 0.08f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        shape.begin(ShapeType.Filled);
        for (int i = 0; i < 5; i++) {
            float r = 50f + i * 60f + (float) Math.sin(timer * 0.5f + i) * 10f;
            shape.setColor(new Color(0.4f, 0f, 0.8f, 0.05f * (5 - i)));
            shape.circle(Constants.SCREEN_WIDTH / 2f, Constants.SCREEN_HEIGHT / 2f, r);
        }
        shape.end();

        batch.begin();
        ResourceManager rm = ResourceManager.getInstance();

        rm.getTitleFont().setColor(new Color(0.8f, 0.2f, 1f, 1f));
        rm.getTitleFont().draw(batch, "JUJUTSU KAISEN",
            Constants.SCREEN_WIDTH / 2f - 180f, Constants.SCREEN_HEIGHT - 80f);

        rm.getUiFont().setColor(Color.WHITE);
        rm.getUiFont().draw(batch, "Domain Expansion",
            Constants.SCREEN_WIDTH / 2f - 90f, Constants.SCREEN_HEIGHT - 120f);

        rm.getUiFont().setColor(Color.LIGHT_GRAY);
        rm.getUiFont().draw(batch,
            "CONTROLES:", 80f, 280f);
        rm.getSmallFont().draw(batch,
            "Flechas / WASD  Mover & Saltar\n" +
                "Q            Red (Puño divergente)\n" +
                "E             Blue (Atracción)\n" +
                "X             Purple (Morado Vacío)\n" +
                "Z             Expansión de dominio (100 EM)\n\n" +
                "Recoge energia maltida derrotando enemigos.\n" +
                "Curate con las bolas de vida que hay en el nivel.\n" +
                "Vence a Sukuna y Toji par poder salvar a Yuji!",
            80f, 255f);

        float alpha = 0.5f + 0.5f * (float) Math.sin(timer * 3f);
        rm.getUiFont().setColor(new Color(1f, 1f, 0.2f, alpha));
        rm.getUiFont().draw(batch, "PULSA ENTER PARA EMPEZAR",
            Constants.SCREEN_WIDTH / 2f - 120f, Constants.SCREEN_HEIGHT / 2f);
        rm.getSmallFont().draw(batch, "PULSA [ O ] PARA OPCIONES", Constants.SCREEN_WIDTH / 2f - 80f, 180f);
        rm.getSmallFont().draw(batch, "PULSA [ L ] PARA VER LAS LEADERBOARDS", Constants.SCREEN_WIDTH / 2f - 130f, 210f);
        batch.end();
        if (Gdx.input.isKeyJustPressed(Keys.O)) {
            game.setScreen(new OptionsScreen(game));
        }
        if (Gdx.input.isKeyJustPressed(Keys.L)) {
            game.setScreen(new LeaderboardScreen(game));
        }
        if (Gdx.input.isKeyJustPressed(Keys.ENTER) || Gdx.input.isKeyJustPressed(Keys.SPACE)) {
            game.setScreen(new GameScreen(game));
            dispose();
        }
    }

    @Override public void show()   {}
    @Override public void resize(int w, int h) {}
    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}

    @Override
    public void dispose() {
        batch.dispose();
        shape.dispose();
    }
}
