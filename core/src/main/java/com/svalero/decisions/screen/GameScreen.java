package com.svalero.decisions.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class GameScreen implements Screen {

    private SpriteBatch batch;
    private Texture background;
    private Texture player ;
    private Vector2 playerPosition;
    private Texture enemy ;
    private Array<Vector2> enemies;

    @Override
    public void show() {
        background = new Texture("gomenamanai.jpg");
        player = new Texture("gojo.png");
        playerPosition = new Vector2(100,100);
        enemy =  new Texture("toji.png");
        enemies = new Array<>();
        for (int i = 0 ; i < 3; i++ ){
            Vector2 enemyPosistion = new Vector2(MathUtils.random(0, 1600),  MathUtils.random(0, 900));
            enemies.add(enemyPosistion);
        }
        batch = new SpriteBatch();
    }

    @Override
    public void render(float v) {

        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        batch.begin();
        batch.draw(background, 0, 0,  Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        batch.draw(player, playerPosition.x, playerPosition.y, 100, 120);
        for (Vector2 enemyPosition : enemies){
            batch.draw(enemy, enemyPosition.x, enemyPosition.y, 120, 130);
        }
        batch.end();

        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            playerPosition.x -= 10;
        };
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)){
            playerPosition.x += 10;
        };

        if (Gdx.input.isKeyPressed(Input.Keys.UP)){
            playerPosition.y += 10;
        };
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN)){
            playerPosition.y -= 10;
        }

    }

    @Override
    public void resize(int i, int i1) {

    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {

    }

    @Override
    public void dispose() {

    }
}
