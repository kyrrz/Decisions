package com.svalero.decisions.domain;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.svalero.decisions.manager.ResourceManager;
import com.svalero.decisions.util.Constants;

public class NPCYuta extends NPC {
    public NPCYuta(float x, float y) {
        super(x, y, Constants.YUTA_WIDTH, Constants.YUTA_HEIGHT);
        this.dialogue = "Te prestare mi energia. ¡EM x1.5 activado!";
    }

    @Override
    public void interact(Player player) {
        if (!buffGiven) {
            player.setCeMultiplier(1.5f, 30f);
            buffGiven = true;
        }
        this.dialogOpen = true;
        this.dialogueTimer = DIALOGUE_DURATION;
    }

    @Override
    public void renderSprite(SpriteBatch batch) {
        TextureRegion region = ResourceManager.getInstance().getRegion(ResourceManager.SPR_YUTA);
        if (region != null) {
            float bob = (float) Math.sin(bobTimer * 2.5f) * 3f;
            batch.draw(region, position.x, position.y + bob, bounds.width, bounds.height);
        }
    }
}
