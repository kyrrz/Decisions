package com.svalero.decisions;

import com.badlogic.gdx.Game;
import com.svalero.decisions.screen.GameScreen;
import com.svalero.decisions.screen.MainMenuScreen;

public class Decisions extends Game {

    @Override
    public void create() {
        setScreen(new MainMenuScreen(this));
    }

    @Override
    public void dispose() {
        super.dispose();
    }
}
