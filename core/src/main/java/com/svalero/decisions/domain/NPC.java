package com.svalero.decisions.domain;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.svalero.decisions.manager.ResourceManager;
import com.svalero.decisions.util.Constants;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class NPC {
    private final Vector2 position;
    private final Rectangle bounds;
    private final Rectangle interactZone;
    private String name;
    private String dialogue;

    private boolean buffGiven = false;
    private boolean dialogOpen = false;
    private float dialogueTimer = 0f;
    private float bobTimer = 0f;

    private static final float DIALOGUE_DURATION = 3.5f;

    public NPC(float x, float y) {
        this.position = new Vector2(x, y);
        this.bounds = new Rectangle(x, y, Constants.YUTA_WIDTH, Constants.YUTA_HEIGHT);
        this.interactZone = new Rectangle(x - Constants.YUTA_INTERACT_RANGE / 2f, y, Constants.YUTA_WIDTH + Constants.YUTA_INTERACT_RANGE, Constants.YUTA_HEIGHT);
    }

    public void update(float delta, Player player) {
        bobTimer += delta;
        if (dialogOpen) {
            dialogueTimer -= delta;
            if (dialogueTimer <= 0) dialogOpen = false;

        }
        if (!buffGiven && interactZone.overlaps(player.getBounds())) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.F)||
                Gdx.input.isKeyJustPressed(Input.Keys.UP) ||
                Gdx.input.isKeyJustPressed(Input.Keys.W)) {
                applyBuff(player);
            }
        }
    }

    public void applyBuff(Player player) {
        if (name.equals("YUTA")) player.setCeMultiplier(1.5f, 30f);
        if (name.equals("YUJI")) player.restoreFullCE();
        buffGiven = true;
        dialogOpen = true;
    }

    public void renderSprite(SpriteBatch batch) {
        TextureRegion region = ResourceManager.getInstance().getRegion(ResourceManager.SPR_YUTA);
        if (region == null) return;

        float bob = (float) Math.sin(bobTimer * 2.5f) * 3f;
        float w = Constants.YUTA_WIDTH;
        float h = Constants.YUTA_HEIGHT;
        batch.draw(region, position.x, position.y + bob, w, h);
    }


   public String getDialogueText(){
        if (!dialogOpen) return null;
        return "CE x1.5 for " + (int) Constants.YUTA_BUFF_DURATION + "s!";
   }

    public void setDialogue(String s) {
    }
}

