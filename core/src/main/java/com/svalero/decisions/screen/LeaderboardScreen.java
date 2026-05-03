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

import java.util.List;

import static com.svalero.decisions.manager.TimerManager.formatTime;

public class LeaderboardScreen extends ScreenAdapter {
    private SpriteBatch batch;
    private ShapeRenderer shape;
    private Decisions game  ;
    private float              timer;

    public LeaderboardScreen(Decisions game) {
        this.batch = new SpriteBatch();
        this.shape = new ShapeRenderer();
        this.game = game;
    }

    @Override
    public void render(float delta) {
        timer = delta;
        Gdx.gl.glClearColor(0.02f, 0f, 0.08f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        shape.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < 5; i++) {
            float r = 50f + i * 60f + (float) Math.sin(timer * 0.5f + i) * 10f;
            shape.setColor(new Color(0.4f, 0f, 0.8f, 0.05f * (5 - i)));
            shape.circle(Constants.SCREEN_WIDTH / 2f, Constants.SCREEN_HEIGHT / 2f, r);
        }
        shape.end();
        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            LeaderboardManager.getInstance().clearAll();
            Gdx.app.log("DEBUG", "Leaderboard reseteada");
        }
        batch.begin();
        ResourceManager rm = ResourceManager.getInstance();
        rm.getTitleFont().setColor(new Color(0.8f, 0.2f, 1f, 1f));
        rm.getTitleFont().draw(batch, "RANKINGS",
            Constants.SCREEN_WIDTH / 2f - 110f, Constants.SCREEN_HEIGHT - 80f);
        List<LeaderboardManager.Entry> topEntries = LeaderboardManager.getInstance().getEntries();

        rm.getUiFont().setColor(Color.GRAY);
        rm.getUiFont().draw(batch, "POS", 380, Constants.SCREEN_HEIGHT - 130f);
        rm.getUiFont().draw(batch, "HECHIZERO", 480, Constants.SCREEN_HEIGHT - 130f);
        rm.getUiFont().draw(batch, "TIEMPO", 820, Constants.SCREEN_HEIGHT - 130f);

        float startY = Constants.SCREEN_HEIGHT - 180f;
        float spacing = 40;

        if (topEntries.isEmpty()) {
            rm.getUiFont().draw(batch, "NO HAY REGISTROS TODAVÍA", 500, startY);
        } else {
            for (int i = 0; i < Math.min(topEntries.size(), 10); i++) {
                LeaderboardManager.Entry entry = topEntries.get(i);
                if (i == 0) rm.getUiFont().setColor(Color.CYAN);
                else rm.getUiFont().setColor(Color.WHITE);
                rm.getUiFont().draw(batch, (i + 1) + ".", 380, startY);

                String displayName = entry.name.toUpperCase();
                if (displayName.length() > 12) displayName = displayName.substring(0, 10) + "..";
                rm.getUiFont().draw(batch, displayName, 480, startY);
                rm.getUiFont().setColor(Color.DARK_GRAY);
                rm.getUiFont().draw(batch, "............", 680, startY);

                if (i == 0) rm.getUiFont().setColor(Color.CYAN);
                else rm.getUiFont().setColor(Color.WHITE);
                rm.getUiFont().draw(batch, formatTime(entry.time) + "s", 820, startY);
                startY -= spacing;
            }
        }
        rm.getUiFont().setColor(Color.GRAY);
        rm.getUiFont().draw(batch, "PULSA [ESCAPE] PARA VOLVER", Constants.SCREEN_WIDTH / 2f - 180f, 50);
        batch.end();

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
           game.setScreen(new MainMenuScreen(game));
        }
    }

    private String formatTime(float seconds) {
        int minutes = (int) (seconds / 60);
        int secs = (int) (seconds % 60);
        return String.format("%02d:%02d", minutes, secs);
    }
}
