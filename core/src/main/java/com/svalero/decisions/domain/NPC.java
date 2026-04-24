package com.svalero.decisions.domain;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public abstract class NPC {
    protected Vector2 position;
    protected Rectangle bounds;
    protected Rectangle interactZone;
    protected String dialogue;
    protected boolean buffGiven = false;
    protected boolean dialogOpen = false;
    protected float dialogueTimer = 0f;
    protected float bobTimer = 0f;
    protected static final float DIALOGUE_DURATION = 4.0f;

    public NPC(float x, float y, float width, float height) {
        this.position = new Vector2(x, y);
        this.bounds = new Rectangle(x, y, width, height);
        this.interactZone = new Rectangle(x - 50, y, width + 100, height);
    }

    public void update(float delta, Player player) {
        bobTimer += delta;
        if (dialogOpen) {
            dialogueTimer -= delta;
            if (dialogueTimer <= 0) dialogOpen = false;
        }

        if (interactZone.overlaps(player.getBounds())) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.F)) {
                interact(player);
            }
        }
    }


    public abstract void interact(Player player);


    public abstract void renderSprite(SpriteBatch batch);



    public String getDialogueText() {
        return dialogOpen ? dialogue : null;
    }
}
