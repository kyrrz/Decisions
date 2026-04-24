package com.svalero.decisions;

import com.badlogic.gdx.Game;
import com.svalero.decisions.screen.GameScreen;

public class Decisions extends Game {
    @Override
    public void create() {
        setScreen(new GameScreen());
    }
}
