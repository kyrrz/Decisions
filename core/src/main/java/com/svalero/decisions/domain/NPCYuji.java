package com.svalero.decisions.domain;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.svalero.decisions.manager.ResourceManager;
import com.svalero.decisions.util.Constants;

public class NPCYuji extends NPC {
    public NPCYuji(float x, float y) {
        super(x, y, Constants.YUJI_WIDTH, Constants.YUJI_HEIGHT);
        this.dialogue = "¡Gojo-sensei! Sabia que vendrias. ¡Vayamonos de aqui!";
    }

    @Override
    public void interact(Player player) {
        this.dialogOpen = true;
        this.dialogueTimer = DIALOGUE_DURATION;
        this.buffGiven = true;
    }

    @Override
    public void renderSprite(SpriteBatch batch) {
        TextureRegion region = ResourceManager.getInstance().getRegion(ResourceManager.SPR_YUJI);
        if (region != null) {
            float bob = (float) Math.sin(bobTimer * 3f) * 2f;
            batch.draw(region, position.x, position.y + bob, bounds.width, bounds.height);
        }
    }
}
