package com.svalero.decisions.domain;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.svalero.decisions.util.Constants;
import com.svalero.decisions.util.Decisions.Direction;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public abstract class Character {


    protected Vector2   position;
    protected Vector2   velocity;
    protected Rectangle bounds;
    protected float     hp;
    protected float     maxHp;
    protected boolean   alive;
    protected Direction facing;
    protected boolean   onGround;

    public Character(float x, float y, float width, float height, float maxHp) {
        this.position = new Vector2(x, y);
        this.velocity = new Vector2(0, 0);
        this.bounds   = new Rectangle(x, y, width, height);
        this.maxHp    = maxHp;
        this.hp       = maxHp;
        this.alive    = true;
        this.facing   = Direction.RIGHT;
        this.onGround = false;
    }

    public abstract void update(float delta);
    public abstract void render(SpriteBatch batch);


    public void applyGravity(float delta) {
        if (!onGround) {
            velocity.y += Constants.GRAVITY * delta;
        }
        position.y += velocity.y * delta;
        if (position.y <= Constants.GROUND_Y) {
            position.y = Constants.GROUND_Y;
            velocity.y = 0;
            onGround = true;
        } else {
            onGround = false;
        }
        syncBounds();
    }

    public void takeDamage(float amount) {
        if (!alive) return;
        hp -= amount;
        if (hp <= 0) {
            hp    = 0;
            alive = false;
            onDeath();
        }
    }

    protected void onDeath() {}

    public void syncBounds() {
        bounds.setPosition(position.x, position.y);
    }


}
