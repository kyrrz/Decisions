package com.svalero.decisions.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.Screen;
import com.svalero.decisions.domain.Player;
import com.svalero.decisions.manager.*;
import com.svalero.decisions.util.Constants;
import com.svalero.decisions.util.Decisions.GameState;

public class GameScreen implements Screen {

    private Player      player;
    private LevelManager levelMgr;
    private LogicManager logicMgr;
    private RenderManager renderMgr;
    private AudioManager audioMgr;
    private float transitionTimer = 0f;
    private boolean inTransition = false;
    private float domainCutInTimer = 0f;
    private float domainCutInX = -800f;
    private float gameSpeed = 1f;

    private GameState   state;
    private float       stateTimer;
    private int         currentLevel;

    public GameScreen() {
        ResourceManager.getInstance().loadAll();
        audioMgr = AudioManager.getInstance();
        audioMgr.load();

        renderMgr = RenderManager.getInstance();
        renderMgr.init();
        audioMgr.loadMusic("sounds/background.ogg");
        audioMgr.playMusic();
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
                if (Gdx.input.isKeyJustPressed(Keys.R)) startLevel(0);
                break;
            default:
                break;
        }

        renderMgr.render(player, levelMgr, state, stateTimer, inTransition, transitionTimer, domainCutInX, domainCutInTimer);
    }

    private void updatePlaying(float delta) {
        if (domainCutInTimer > 0) {
            domainCutInTimer -= delta;
            if (domainCutInTimer > 1.2f) {
                domainCutInX += 2500f * delta;
            } else if (domainCutInTimer < 0.5f) {
                domainCutInX += 2500f * delta;
            } else {
                domainCutInX = (Constants.SCREEN_WIDTH / 2f) - 400f;
            }
        }

        if (domainCutInTimer > 0) {
            gameSpeed = 0.05f;
        } else if (player.isDomainActive()) {
            gameSpeed = 0.3f;
        } else {
            gameSpeed = 1.0f;
        }

        float slowedDelta = delta * gameSpeed;

        player.update(slowedDelta);

        if (!player.isDomainActive()) {
            logicMgr.update(slowedDelta, player, levelMgr);
        } else {
            logicMgr.checkCollisions(player, levelMgr);
        }


        if (inTransition) {
            transitionTimer -= delta;
            if (transitionTimer <= 0) {
                inTransition = false;
                startLevel(currentLevel + 1);
                return;
            }
        }

        boolean levelFinished = false;
        if (currentLevel == 0 || currentLevel == 4) {
            if (levelMgr.getCurrentNPC() != null && levelMgr.getCurrentNPC().isBuffGiven() && !levelMgr.getCurrentNPC().isDialogOpen()) {
                levelFinished = true;
            }
        } else if (levelMgr.isLevelComplete() && !levelMgr.isFinalBossLevel()) {
            levelFinished = true;
        }

        if (currentLevel == 3 && levelMgr.getBoss() != null && !levelMgr.getBoss().isAlive()) {
            levelFinished = true;
        }

        if (levelFinished && !inTransition) {
            if (currentLevel >= 4) {
                state = GameState.VICTORY;
            } else {
                inTransition = true;
                transitionTimer = 3.0f;
            }
        }
    }
    @Override public void show()   {

    }
    @Override public void resize(int w, int h) {}
    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {
    }

    @Override
    public void dispose() {
        renderMgr.dispose();
        ResourceManager.getInstance().dispose();
    }
}
