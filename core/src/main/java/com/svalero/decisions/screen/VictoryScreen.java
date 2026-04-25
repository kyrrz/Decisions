package com.svalero.decisions.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.svalero.decisions.Decisions;
import com.svalero.decisions.manager.LeaderboardManager;
import com.svalero.decisions.manager.LeaderboardManager.Entry;
import com.svalero.decisions.manager.ResourceManager;
import com.svalero.decisions.manager.TimerManager;
import com.svalero.decisions.util.Constants;

import java.util.List;

/**
 * Pantalla de victoria:
 *  1. Muestra el tiempo final
 *  2. Permite introducir un nombre (máx 12 chars)
 *  3. Muestra la leaderboard con el nuevo tiempo destacado
 *  4. Botones: Menú principal  |  Jugar de nuevo
 */
public class VictoryScreen implements Screen, InputProcessor {

    private final Decisions game;
    private final float     finalTime;

    private final SpriteBatch     batch;
    private final ShapeRenderer   shape;
    private final OrthographicCamera camera;

    private enum Phase { NAME_INPUT, LEADERBOARD }
    private Phase phase = Phase.NAME_INPUT;

    private StringBuilder nameBuffer = new StringBuilder();
    private static final int MAX_NAME = 12;

    private int    playerRank   = -1;
    private float  cursorBlink  = 0f;
    private float  timer        = 0f;

    private static final float BTN_W = 220f;
    private static final float BTN_H = 36f;
    private static final float BTN_Y = 30f;
    private final float btnMenuX  = Constants.SCREEN_WIDTH / 2f - BTN_W - 20f;
    private final float btnReplayX= Constants.SCREEN_WIDTH / 2f + 20f;

    public VictoryScreen(Decisions game, float finalTime) {
        this.game      = game;
        this.finalTime = finalTime;

        batch  = new SpriteBatch();
        shape  = new ShapeRenderer();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);

        Gdx.input.setInputProcessor(this);
    }

    @Override
    public void render(float delta) {
        timer      += delta;
        cursorBlink = (cursorBlink + delta) % 1f;

        Gdx.gl.glClearColor(0.02f, 0f, 0.08f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        batch.setProjectionMatrix(camera.combined);
        shape.setProjectionMatrix(camera.combined);

        renderBackground();

        if (phase == Phase.NAME_INPUT) renderNameInput();
        else                           renderLeaderboard();
    }

    private void renderBackground() {
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(new Color(0.02f, 0f, 0.08f, 1f));
        shape.rect(0, 0, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);
        for (int i = 1; i <= 5; i++) {
            float r = 60f * i + (float) Math.sin(timer * 0.8f + i) * 12f;
            shape.setColor(new Color(0.45f, 0f, 0.75f, 0.06f * (6 - i)));
            shape.circle(Constants.SCREEN_WIDTH / 2f, Constants.SCREEN_HEIGHT / 2f, r);
        }
        shape.end();
    }

    private void renderNameInput() {
        ResourceManager rm = ResourceManager.getInstance();

        batch.begin();

        rm.getTitleFont().setColor(new Color(0.85f, 0.3f, 1f, 1f));
        rm.getTitleFont().draw(batch, "¡VICTORIA!", Constants.SCREEN_WIDTH / 2f - 120f,
            Constants.SCREEN_HEIGHT - 60f);

        rm.getUiFont().setColor(Color.GOLD);
        rm.getUiFont().draw(batch, "Tiempo: " + TimerManager.formatTime(finalTime),
            Constants.SCREEN_WIDTH / 2f - 90f, Constants.SCREEN_HEIGHT - 110f);

        rm.getUiFont().setColor(Color.WHITE);
        rm.getUiFont().draw(batch, "Introduce tu nombre:",
            Constants.SCREEN_WIDTH / 2f - 110f, Constants.SCREEN_HEIGHT / 2f + 60f);

        batch.end();

        float boxW = 280f, boxH = 40f;
        float boxX = Constants.SCREEN_WIDTH / 2f - boxW / 2f;
        float boxY = Constants.SCREEN_HEIGHT / 2f;

        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(new Color(0.1f, 0f, 0.2f, 1f));
        shape.rect(boxX, boxY, boxW, boxH);
        shape.end();

        shape.begin(ShapeRenderer.ShapeType.Line);
        shape.setColor(new Color(0.6f, 0.2f, 1f, 1f));
        shape.rect(boxX, boxY, boxW, boxH);
        shape.end();

        batch.begin();
        String display = nameBuffer.toString() + (cursorBlink < 0.5f ? "|" : " ");
        rm.getUiFont().setColor(Color.WHITE);
        rm.getUiFont().draw(batch, display, boxX + 10f, boxY + boxH - 8f);

        rm.getSmallFont().setColor(Color.LIGHT_GRAY);
        rm.getSmallFont().draw(batch, "ENTER para confirmar  |  ESC para saltar",
            Constants.SCREEN_WIDTH / 2f - 150f, Constants.SCREEN_HEIGHT / 2f - 30f);

        batch.end();
    }

    private void renderLeaderboard() {
        ResourceManager rm  = ResourceManager.getInstance();
        List<Entry>     top = LeaderboardManager.getInstance().getEntries();

        batch.begin();
        rm.getTitleFont().setColor(new Color(0.85f, 0.3f, 1f, 1f));
        rm.getTitleFont().draw(batch, "LEADERBOARD",
            Constants.SCREEN_WIDTH / 2f - 145f, Constants.SCREEN_HEIGHT - 30f);
        rm.getUiFont().setColor(Color.GOLD);
        rm.getUiFont().draw(batch, "Tu tiempo: " + TimerManager.formatTime(finalTime),
            Constants.SCREEN_WIDTH / 2f - 100f, Constants.SCREEN_HEIGHT - 75f);
        float tableX = Constants.SCREEN_WIDTH / 2f - 200f;
        float rowH   = 28f;
        float startY = Constants.SCREEN_HEIGHT - 115f;

        rm.getUiFont().setColor(new Color(0.7f, 0.5f, 1f, 1f));
        rm.getUiFont().draw(batch, "#   NOMBRE              TIEMPO", tableX, startY);
        batch.end();

        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(new Color(0.5f, 0.2f, 0.8f, 0.6f));
        shape.rect(tableX, startY - 18f, 400f, 2f);
        shape.end();

        batch.begin();
        for (int i = 0; i < top.size(); i++) {
            Entry  e   = top.get(i);
            float  y   = startY - 22f - i * rowH;
            boolean isPlayer = (i == playerRank);

            if (isPlayer) {
                batch.end();
                shape.begin(ShapeRenderer.ShapeType.Filled);
                shape.setColor(new Color(0.4f, 0f, 0.7f, 0.35f));
                shape.rect(tableX - 5f, y - 18f, 410f, rowH);
                shape.end();
                batch.begin();
                rm.getUiFont().setColor(Color.GOLD);
            } else {
                rm.getUiFont().setColor(i < 3
                    ? new Color(1f, 0.85f, 0.2f, 1f)
                    : Color.WHITE);
            }

            String medal = i == 0 ? "1st" : i == 1 ? "2nd" : i == 2 ? "3rd" : (i + 1) + "th";
            rm.getUiFont().draw(batch,
                String.format("%-4s %-20s %s", medal, e.name, TimerManager.formatTime(e.time)),
                tableX, y);
        }

        batch.end();
        renderButtons();
    }

    private void renderButtons() {
        ResourceManager rm = ResourceManager.getInstance();

        float mx = Gdx.input.getX();
        float my = Constants.SCREEN_HEIGHT - Gdx.input.getY();

        boolean hoverMenu   = mx >= btnMenuX   && mx <= btnMenuX   + BTN_W && my >= BTN_Y && my <= BTN_Y + BTN_H;
        boolean hoverReplay = mx >= btnReplayX && mx <= btnReplayX + BTN_W && my >= BTN_Y && my <= BTN_Y + BTN_H;

        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(hoverMenu ? new Color(0.5f, 0.1f, 0.8f, 1f) : new Color(0.2f, 0.05f, 0.35f, 1f));
        shape.rect(btnMenuX, BTN_Y, BTN_W, BTN_H);
        shape.setColor(hoverReplay ? new Color(0.5f, 0.1f, 0.8f, 1f) : new Color(0.2f, 0.05f, 0.35f, 1f));
        shape.rect(btnReplayX, BTN_Y, BTN_W, BTN_H);
        shape.end();

        batch.begin();
        rm.getUiFont().setColor(Color.WHITE);
        rm.getUiFont().draw(batch, "MENU PRINCIPAL", btnMenuX + 20f,  BTN_Y + BTN_H - 8f);
        rm.getUiFont().draw(batch, "JUGAR DE NUEVO", btnReplayX + 20f, BTN_Y + BTN_H - 8f);
        batch.end();
    }

    @Override
    public boolean keyDown(int keycode) {
        if (phase == Phase.NAME_INPUT) {
            if (keycode == Input.Keys.ENTER || keycode == Input.Keys.NUMPAD_ENTER) {
                submitName();
            } else if (keycode == Input.Keys.ESCAPE) {
                submitName();
            } else if (keycode == Input.Keys.BACKSPACE && nameBuffer.length() > 0) {
                nameBuffer.deleteCharAt(nameBuffer.length() - 1);
            }
        } else {
            if (keycode == Input.Keys.R) goReplay();
            if (keycode == Input.Keys.ESCAPE) goMenu();
        }
        return true;
    }

    @Override
    public boolean keyTyped(char character) {
        if (phase == Phase.NAME_INPUT) {
            if (character >= 32 && character < 127 && nameBuffer.length() < MAX_NAME) {
                nameBuffer.append(character);
            }
        }
        return true;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (phase != Phase.LEADERBOARD) return false;
        float mx = screenX;
        float my = Constants.SCREEN_HEIGHT - screenY;

        if (mx >= btnMenuX && mx <= btnMenuX + BTN_W && my >= BTN_Y && my <= BTN_Y + BTN_H) {
            goMenu();
        } else if (mx >= btnReplayX && mx <= btnReplayX + BTN_W && my >= BTN_Y && my <= BTN_Y + BTN_H) {
            goReplay();
        }
        return true;
    }

    private void submitName() {
        playerRank = LeaderboardManager.getInstance().addEntry(nameBuffer.toString(), finalTime);
        phase = Phase.LEADERBOARD;
    }

    private void goMenu() {
        game.setScreen(new MainMenuScreen(game));
        dispose();
    }

    private void goReplay() {
        TimerManager.getInstance().reset();
        game.setScreen(new GameScreen(game));
        dispose();
    }

    @Override public void show()              { Gdx.input.setInputProcessor(this); }
    @Override public void resize(int w, int h) {}
    @Override public void pause()             {}
    @Override public void resume()            {}
    @Override public void hide()              {}
    @Override public void dispose()           { batch.dispose(); shape.dispose(); }

    @Override public boolean keyUp(int k)                                          { return false; }
    @Override public boolean touchUp(int x, int y, int p, int b)                  { return false; }
    @Override public boolean touchCancelled(int x, int y, int p, int b)           { return false; }
    @Override public boolean touchDragged(int x, int y, int p)                    { return false; }
    @Override public boolean mouseMoved(int x, int y)                             { return false; }
    @Override public boolean scrolled(float ax, float ay)                         { return false; }
}
