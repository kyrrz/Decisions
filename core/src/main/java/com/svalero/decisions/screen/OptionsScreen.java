package com.svalero.decisions.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.svalero.decisions.Decisions;
import com.svalero.decisions.manager.AudioManager;
import com.svalero.decisions.manager.ConfigurationManager;
import com.svalero.decisions.manager.ResourceManager;
import com.svalero.decisions.util.Constants;

public class OptionsScreen implements Screen {
    private final Decisions game;
    private final SpriteBatch batch;
    private final ShapeRenderer shape;
    private final ConfigurationManager config;
    private int selectedOption = 0;

    public OptionsScreen(Decisions game) {
        this.game = game;
        this.batch = new SpriteBatch();
        this.shape = new ShapeRenderer();
        this.config = ConfigurationManager.getInstance();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.02f, 0f, 0.08f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        handleInput();

        batch.begin();
        ResourceManager rm = ResourceManager.getInstance();
        GlyphLayout layout = new GlyphLayout();

        rm.getTitleFont().setColor(Color.CYAN);
        layout.setText(rm.getTitleFont(), "CONFIGURACION");
        rm.getTitleFont().draw(batch, layout, (Constants.SCREEN_WIDTH - layout.width) / 2f, Constants.SCREEN_HEIGHT - 100f);

        Color colorVol = (selectedOption == 0) ? Color.YELLOW : Color.WHITE;
        rm.getUiFont().setColor(colorVol);
        rm.getUiFont().draw(batch, "VOLUMEN MAESTRO: " + (int)(config.getMasterVolume() * 100) + "%", 400f, 500f);

        Color colorDif = (selectedOption == 1) ? Color.YELLOW : Color.WHITE;
        rm.getUiFont().setColor(colorDif);
        String difText = config.getDifficultyMultiplier() == 1.0f ? "FACIL" : (config.getDifficultyMultiplier() == 1.5f ? "NORMAL" : "DIFICIL");
        rm.getUiFont().draw(batch, "DIFICULTAD: " + difText, 400f, 400f);

        Color colorBack = (selectedOption == 2) ? Color.YELLOW : Color.WHITE;
        rm.getUiFont().setColor(colorBack);
        rm.getUiFont().draw(batch, "<- VOLVER AL MENU", 400f, 300f);

        rm.getSmallFont().draw(batch, "Usa ARRIBAS/ABAJO para seleccionar y IZQUIERDA/DERECHA para cambiar valores", 400f, 150f);
        batch.end();

        shape.setProjectionMatrix(batch.getProjectionMatrix());
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(Color.GRAY);
        shape.rect(700, 485, 200, 20);
        shape.setColor(Color.CYAN);
        shape.rect(700, 485, 200 * config.getMasterVolume(), 20);
        shape.end();
    }

    private void handleInput() {
        if (Gdx.input.isKeyJustPressed(Keys.UP)) {
            selectedOption = (selectedOption - 1 + 3) % 3;
        }
        if (Gdx.input.isKeyJustPressed(Keys.DOWN)) {
            selectedOption = (selectedOption + 1) % 3;
        }

        if (selectedOption == 0) {
            float currentVol = config.getMasterVolume();
            if (Gdx.input.isKeyPressed(Keys.LEFT)) {
                config.setMasterVolume(Math.max(0, currentVol - 0.01f));
            }
            if (Gdx.input.isKeyPressed(Keys.RIGHT)) {
                config.setMasterVolume(Math.min(1, currentVol + 0.01f));
            }
            if (Gdx.input.isKeyPressed(Keys.LEFT) || Gdx.input.isKeyPressed(Keys.RIGHT)) {
                AudioManager.getInstance().updateMusicVolume();
            }
        }

        if (selectedOption == 1) {
            if (Gdx.input.isKeyJustPressed(Keys.LEFT) || Gdx.input.isKeyJustPressed(Keys.RIGHT)) {
                if (config.getDifficultyMultiplier() == 1.0f) config.setDifficultyMultiplier(1.5f);
                else if (config.getDifficultyMultiplier() == 1.5f) config.setDifficultyMultiplier(2.0f);
                else config.setDifficultyMultiplier(1.0f);
            }
        }

        if (selectedOption == 2 && Gdx.input.isKeyJustPressed(Keys.ENTER)) {
            game.setScreen(new MainMenuScreen(game));
        }
        if (Gdx.input.isKeyJustPressed(Keys.ESCAPE)) {
            game.setScreen(new MainMenuScreen(game));
        }
    }

    @Override public void show() {}
    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() { batch.dispose(); shape.dispose(); }
}
