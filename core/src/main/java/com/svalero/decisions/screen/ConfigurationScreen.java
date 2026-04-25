package com.svalero.decisions.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.svalero.decisions.Decisions;
import com.svalero.decisions.manager.ConfigurationManager;

public abstract class ConfigurationScreen implements Screen {
    private float volume;
    private final Decisions game;
    public ConfigurationScreen(Decisions game) {
        this.game = game;
    }
    @Override
    public void show() {
        volume = ConfigurationManager.getInstance().getMasterVolume();
    }

    @Override
    public void render(float delta) {

        if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            volume = Math.min(1f, volume + 0.1f);
            ConfigurationManager.getInstance().setMasterVolume(volume);
            System.out.println("Volumen: " + volume);
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            volume = Math.max(0f, volume - 0.1f);
            ConfigurationManager.getInstance().setMasterVolume(volume);
            System.out.println("Volumen: " + volume);
        }


        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new MainMenuScreen(game));
        }
    }}
