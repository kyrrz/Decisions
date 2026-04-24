package com.svalero.decisions.domain;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import lombok.Data;


@Data
public class Item {

    public enum ItemType { CURSED_ENERGY, LIFE }

    protected Vector2   position;
    protected Rectangle bounds;
    protected boolean   collected;
    protected ItemType  type;
    protected float     value;
    protected float     bobTimer;

    private static final float ITEM_SIZE = 16f;
    private static final float BOB_SPEED = 3f;
    private static final float BOB_AMP   = 4f;

    public Item(float x, float y, ItemType type, float value) {
        this.position  = new Vector2(x, y);
        this.bounds    = new Rectangle(x, y, ITEM_SIZE, ITEM_SIZE);
        this.type      = type;
        this.value     = value;
        this.collected = false;
        this.bobTimer  = 0f;
    }

    public void update(float delta) {
        bobTimer += delta;
        float bobOffset = (float) Math.sin(bobTimer * BOB_SPEED) * BOB_AMP;
        bounds.setPosition(position.x, position.y + bobOffset);
    }

    public void render(ShapeRenderer shape) {
        if (collected) return;
        shape.setColor(type == ItemType.CURSED_ENERGY ? new Color(0.4f, 0f, 0.8f, 1f) : Color.GREEN);
        shape.circle(bounds.x + ITEM_SIZE / 2, bounds.y + ITEM_SIZE / 2, ITEM_SIZE / 2);
    }

    public void collect() { collected = true; }


}
