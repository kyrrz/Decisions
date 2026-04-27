package com.svalero.decisions.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.Screen;
import com.svalero.decisions.Decisions;
import com.svalero.decisions.domain.Enemy;
import com.svalero.decisions.domain.Player;
import com.svalero.decisions.manager.*;
import com.svalero.decisions.util.Constants;
import com.svalero.decisions.util.Decisions.GameState;

public class GameScreen implements Screen {

    private final Decisions game;

    private Player        player;
    private LevelManager  levelMgr;
    private LogicManager  logicMgr;
    private RenderManager renderMgr;
    private AudioManager   audioMgr;
    private ConfigurationManager configMgr;

    private float   transitionTimer = 0f;
    private boolean inTransition    = false;
    private float   cutInTimer      = 0f;
    private float   cutInX          = 0f;

    private GameState state;
    private float     stateTimer;
    private int       currentLevel;
    private boolean   isPaused;

    private boolean getoHasSpoken = false;
    private boolean yujiHasSpoken = false;

    public GameScreen(Decisions game) {
        this.game = game;
        ResourceManager.getInstance().loadAll();
        renderMgr = RenderManager.getInstance();
        renderMgr.init();
        audioMgr = AudioManager.getInstance();
        audioMgr.load();
        audioMgr.playMusic();
        levelMgr  = LevelManager.getInstance();
        logicMgr  = LogicManager.getInstance();
        TimerManager.getInstance().reset();
        startLevel(0);
    }

    private void startLevel(int level) {
        float savedCE = (player != null) ? player.getCursedEnergy() : 0f;
        currentLevel  = level;
        levelMgr.loadLevel(level);
        player = new Player(80f, Constants.GROUND_Y);
        player.setCursedEnergy(savedCE);
        state      = GameState.PLAYING;
        stateTimer = 0f;
        if (level == 2 || level == 3) {
            this.cutInTimer = 2.5f;
            this.cutInX = -800f;

            for (Enemy e : levelMgr.getEnemies()) {
                e.setActivationTimer(5.0f);
            }
            if (levelMgr.getBoss() != null) {
                levelMgr.getBoss().setActivationTimer(5.0f);
            }

            player.setStartWaitTimer(5.0f);
        } else {
            this.cutInTimer = 0f;
            player.setStartWaitTimer(0f);
        }
    }

    @Override
    public void render(float delta) {
        stateTimer += delta;

        TimerManager.getInstance().update(delta);
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            if (state == GameState.PLAYING) state = GameState.PAUSED;
            else if (state == GameState.PAUSED ) state = GameState.PLAYING;
        }

        switch (state) {
            case PLAYING:
            case DOMAIN_EXPANSION:
                updatePlaying(delta);
                break;
            case GAME_OVER:
                if (Gdx.input.isKeyJustPressed(Keys.R)) {
                    fullReset();
                }
                break;
            case PAUSED:
                handlePauseInput();
                break;
            default:
                break;
        }

        renderMgr.render(player, levelMgr, state, stateTimer,
                inTransition, transitionTimer, cutInX, cutInTimer);
        }

    private void handlePauseInput() {
        float vol = ConfigurationManager.getInstance().getMasterVolume();
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            ConfigurationManager.getInstance().setMasterVolume(Math.min(1f, vol + 0.1f));
            audioMgr.updateMusicVolume();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            ConfigurationManager.getInstance().setMasterVolume(Math.max(0f, vol - 0.1f));
            audioMgr.updateMusicVolume();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.M)) {
            ResourceManager.getInstance().stopBackgroundMusic();
            game.setScreen(new MainMenuScreen(game));
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.Q)) {
            Gdx.app.exit();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            fullReset();
        }

    }

    private void fullReset() {
        this.getoHasSpoken = false;
        this.yujiHasSpoken = false;
        TimerManager.getInstance().reset();
        resetPlayerStatus();
        startLevel(0);
        this.state = GameState.PLAYING;
    }
    private void resetPlayerStatus() {
        player.setLives(Constants.PLAYER_MAX_LIVES);
        player.setHp(Constants.PLAYER_MAX_HP);
        player.setCursedEnergy(0);
        player.setAlive(true);
        player.setCeMultiplier(1.0f);
        player.getPosition().set(100, 100);
        player.getVelocity().set(0,0);
    }



    private void updatePlaying(float delta) {
        boolean wasDomainActive = player.isDomainActive();

        player.update(delta);
        GameState result = logicMgr.update(delta, player, levelMgr);
        if (!wasDomainActive && player.isDomainActive()) {
            cutInTimer = 2.0f;
            cutInX = -800f;
        }
        if (cutInTimer > 0) {
            cutInTimer -= delta;
            if (cutInX < 0f) {
                cutInX += 1800f * delta;
                if (cutInX > 0f) cutInX = 0f;
            }
        }

        if (result == GameState.GAME_OVER) {
            state = GameState.GAME_OVER;
            return;
        }
        if (result == GameState.DOMAIN_EXPANSION) state = GameState.DOMAIN_EXPANSION;

        if (currentLevel == 0 && !getoHasSpoken
                && levelMgr.getCurrentNPC() != null
                && levelMgr.getCurrentNPC().isBuffGiven()) {
            TimerManager.getInstance().start();
            getoHasSpoken = true;
        }

        if (currentLevel == 4 && !yujiHasSpoken
                && levelMgr.getCurrentNPC() != null
                && levelMgr.getCurrentNPC().isBuffGiven() && !levelMgr.getCurrentNPC().isDialogOpen()) {
            TimerManager.getInstance().stop();

            yujiHasSpoken = true;
            float finalTime = TimerManager.getInstance().getElapsed();

            game.setScreen(new VictoryScreen(game, finalTime));
            return;

        }
        if (inTransition) {
            transitionTimer -= delta;
            if (transitionTimer <= 0f) {
                inTransition = false;
                advanceLevel();
            }
            return;
        }
        boolean levelFinished = false;

        if (currentLevel == 0 || currentLevel == 4) {
            if (levelMgr.getCurrentNPC() != null
                    && levelMgr.getCurrentNPC().isBuffGiven()
                    && !levelMgr.getCurrentNPC().isDialogOpen()) {
                levelFinished = true;
            }
        } else if (currentLevel == 3) {
            if (levelMgr.getBoss() != null && !levelMgr.getBoss().isAlive()) levelFinished = true;
        } else {
            if (levelMgr.isLevelComplete()) levelFinished = true;
        }

        if (levelFinished) {
            inTransition = true;
            transitionTimer = 3.0f;
        }

    }

    private void advanceLevel() {
        if (currentLevel >= 4) {
            game.setScreen(new MainMenuScreen(game));
            return;
        }
        startLevel(currentLevel + 1);
    }



    @Override public void show()              {}
    @Override public void resize(int w, int h) {}
    @Override public void pause()             {}
    @Override public void resume()            {}
    @Override public void hide()              {
        ResourceManager.getInstance().stopBackgroundMusic();
    }

    @Override
    public void dispose() {
        renderMgr.dispose();
        ResourceManager.getInstance().dispose();
    }
}
