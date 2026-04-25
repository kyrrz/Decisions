package com.svalero.decisions.domain;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.svalero.decisions.manager.AnimationManager;
import com.svalero.decisions.manager.ResourceManager;
import com.svalero.decisions.util.Constants;

public class NPCGeto extends NPC {
    public NPCGeto(float x, float y) {
        super(x, y, Constants.GETO_WIDTH, Constants.GETO_HEIGHT);
        this.dialogue = "Gojo... Sukuna tiene a Itadori en el templo. ¡Ve rapido!";
    }

    @Override
    public void interact(Player player) {
        player.setCursedEnergy(player.getCursedEnergy() + 100f);
        this.dialogOpen    = true;
        this.dialogueTimer = DIALOGUE_DURATION;
        this.buffGiven     = true;
    }

    @Override
    public void renderSprite(SpriteBatch batch) {
        TextureRegion region = ResourceManager.getInstance().getRegion(ResourceManager.SPR_GETO);
        if (region != null) {
            batch.draw(region, position.x, position.y , bounds.width, bounds.height);
        }
    }
}
