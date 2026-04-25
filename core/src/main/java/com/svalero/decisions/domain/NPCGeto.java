package com.svalero.decisions.domain;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.svalero.decisions.manager.AnimationManager;
import com.svalero.decisions.manager.ResourceManager;
import com.svalero.decisions.util.Constants;

public class NPCGeto extends NPC {

    private static final String ENTITY_ID = "geto_npc";
    private String lastAnimKey = "";

    public NPCGeto(float x, float y) {
        super(x, y, Constants.YUTA_WIDTH, Constants.YUTA_HEIGHT);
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
    public void update(float delta, Player player) {
        super.update(delta, player);
        AnimationManager.getInstance().update(ENTITY_ID, delta); }

    @Override
    public void renderSprite(SpriteBatch batch) {
        AnimationManager am = AnimationManager.getInstance();
        String animKey = dialogOpen ? "geto_attack" : "geto_idle";

        if (!animKey.equals(lastAnimKey)) {
            am.resetTimer(ENTITY_ID);
            lastAnimKey = animKey;
        }

        if (am.hasAnimation(animKey)) {
            TextureRegion frame = am.getFrame(animKey, ENTITY_ID);
            if (frame != null) {
                batch.setColor(Color.WHITE);
                batch.draw(frame, position.x, position.y , Constants.GETO_WIDTH, Constants.GETO_HEIGHT);
                return;
            }
        }

        TextureRegion region = ResourceManager.getInstance().getRegion(ResourceManager.SPR_GETO);
        if (region != null) {
            batch.draw(region, position.x, position.y , Constants.GETO_WIDTH, Constants.GETO_HEIGHT);
        }
    }
}
