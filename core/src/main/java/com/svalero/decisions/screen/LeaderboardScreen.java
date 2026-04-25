package com.svalero.decisions.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.svalero.decisions.manager.LeaderboardManager;
import com.svalero.decisions.manager.ResourceManager;
import com.svalero.decisions.util.Constants;
import com.svalero.decisions.Decisions;

public class LeaderboardScreen extends ScreenAdapter {
    private SpriteBatch batch;
    private ShapeRenderer shape;
    private Decisions game  ;

    public LeaderboardScreen(Decisions game) {
        this.batch = new SpriteBatch();
        this.shape = new ShapeRenderer();
        this.game = game;
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.01f, 0.01f, 0.05f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(0.1f, 0.1f, 0.2f, 0.8f);
        shape.rect(400, 150, 800, 600); // Caja del ranking
        shape.end();

        batch.begin();
        ResourceManager rm = ResourceManager.getInstance();

        rm.getTitleFont().setColor(Color.CYAN);
        rm.getTitleFont().draw(batch, "TOP SORCERERS", 600, 820);


        rm.getUiFont().setColor(Color.WHITE);
        rm.getUiFont().draw(batch, LeaderboardManager.getInstance().getEntries().toString(), 500, 650);
        rm.getUiFont().draw(batch, "2. OKKOTSU YUTA ........ 01:12s", 500, 580);
        rm.getUiFont().draw(batch, "3. FUSHIGURO TOJI ...... 01:30s", 500, 510);
        rm.getUiFont().draw(batch, "4. ITADORI YUJI ........ 02:05s", 500, 440);


        rm.getUiFont().setColor(Color.GRAY);
        rm.getUiFont().draw(batch, "PULSA [ESCAPE] PARA VOLVER", 600, 100);
        batch.end();


        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
           game.setScreen(new MainMenuScreen(game));
        }
    }
}
