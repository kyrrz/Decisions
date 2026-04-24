package com.svalero.decisions.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.Screen;
import com.svalero.decisions.domain.Player;
import com.svalero.decisions.manager.ConfigurationManager;
import com.svalero.decisions.manager.LevelManager;
import com.svalero.decisions.manager.LogicManager;
import com.svalero.decisions.manager.RenderManager;
import com.svalero.decisions.manager.ResourceManager;
import com.svalero.decisions.util.Constants;
import com.svalero.decisions.util.Decisions.GameState;

public class GameScreen implements Screen {

    private Player      player;
    private LevelManager levelMgr;
    private LogicManager logicMgr;
    private RenderManager renderMgr;

    private GameState   state;
    private float       stateTimer;
    private int         currentLevel;

    public GameScreen() {
        ResourceManager.getInstance().loadAll();
        renderMgr = RenderManager.getInstance();
        renderMgr.init();

        levelMgr  = LevelManager.getInstance();
        logicMgr  = LogicManager.getInstance();

        startLevel(0);
    }

    private void startLevel(int level) {
        float currentCE = (player != null) ? player.getCursedEnergy() : 0f;
        currentLevel = level;
        levelMgr.loadLevel(level);

        player = new Player(80f, Constants.GROUND_Y);
        player.setCursedEnergy(currentCE);

        state = GameState.PLAYING;
    }

    @Override
    public void render(float delta) {
        stateTimer += delta;

        switch (state) {
            case PLAYING:
            case DOMAIN_EXPANSION:
                updatePlaying(delta);
                break;
            case GAME_OVER:
            case VICTORY:
                if (Gdx.input.isKeyJustPressed(Keys.R)) startLevel(1);
                break;
            default:
                break;
        }

        renderMgr.render(player, levelMgr, state, stateTimer);
    }

    private void updatePlaying(float delta) {
        player.update(delta);
        GameState result = logicMgr.update(delta, player, levelMgr);
        if (currentLevel == 0) {
            if (levelMgr.getCurrentNPC() != null && levelMgr.getCurrentNPC().isBuffGiven()) {
                startLevel(1);
                return;
            }
        }
        if (result == GameState.GAME_OVER) {
            state = GameState.GAME_OVER;
            stateTimer = 0;
            return;
        }

        if (currentLevel == 4) {
            if (levelMgr.getCurrentNPC() != null && levelMgr.getCurrentNPC().isBuffGiven()) {
                state = GameState.VICTORY;
            }
        }


        if (levelMgr.isFinalBossLevel()) {
            if (levelMgr.getBoss() != null && !levelMgr.getBoss().isAlive()) {
                startLevel(4);
            } else {
            state = GameState.PLAYING;}
        }

        if(currentLevel == 4 && levelMgr.getCurrentNPC().isBuffGiven()){
            state = GameState.VICTORY;
        }

        if (result == GameState.PLAYING && levelMgr.isLevelComplete() && !levelMgr.isFinalBossLevel()) {
            int next = currentLevel + 1;
            if (next <= levelMgr.getTotalLevels()) {
                startLevel(next);
            } else {
                state = GameState.VICTORY;
            }
        }
    }

    @Override public void show()   {}
    @Override public void resize(int w, int h) {}
    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}

    @Override
    public void dispose() {
        renderMgr.dispose();
        ResourceManager.getInstance().dispose();
    }
}
