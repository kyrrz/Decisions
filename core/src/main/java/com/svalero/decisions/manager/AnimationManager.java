package com.svalero.decisions.manager;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

import java.util.HashMap;
import java.util.Map;

public class AnimationManager {

    private static AnimationManager instance;

    private final Map<String, Animation<TextureRegion>> animations = new HashMap<>();
    private final Map<String, Float> stateTimers = new HashMap<>();

    private AnimationManager() {}

    public static AnimationManager getInstance() {
        if (instance == null) instance = new AnimationManager();
        return instance;
    }


    public void register(String key, Array<TextureRegion> frames,
                         float frameDuration, Animation.PlayMode playMode) {
        animations.put(key, new Animation<>(frameDuration, frames, playMode));
    }

    public void register(String key, Array<TextureRegion> frames, float frameDuration) {
        register(key, frames, frameDuration, Animation.PlayMode.LOOP);
    }

    public void update(String entityId, float delta) {
        float current = stateTimers.getOrDefault(entityId, 0f);
        stateTimers.put(entityId, current + delta);
    }

    public void resetTimer(String entityId) {
        stateTimers.put(entityId, 0f);
    }

    public float getTimer(String entityId) {
        return stateTimers.getOrDefault(entityId, 0f);
    }
    public TextureRegion getFrame(String animKey, String entityId) {
        Animation<TextureRegion> anim = animations.get(animKey);
        if (anim == null) return null;
        float t = stateTimers.getOrDefault(entityId, 0f);
        return anim.getKeyFrame(t);
    }

    public boolean isAnimationFinished(String animKey, String entityId) {
        Animation<TextureRegion> anim = animations.get(animKey);
        if (anim == null) return true;
        float t = stateTimers.getOrDefault(entityId, 0f);
        return anim.isAnimationFinished(t);
    }


    public void draw(SpriteBatch batch, String animKey, String entityId,
                     float x, float y, float targetHeight, boolean flipX) {
        TextureRegion frame = getFrame(animKey, entityId);
        if (frame == null) return;

        float scale = targetHeight / frame.getRegionHeight();
        float finalWidth = frame.getRegionWidth() * scale;
        boolean wasFlipped = frame.isFlipX();
        if (flipX != wasFlipped) frame.flip(true, false);
        float centerX = x - (finalWidth / 2f);
        batch.draw(frame, centerX, y, finalWidth, targetHeight);

        if (flipX != wasFlipped) frame.flip(true, false);
    }
    public boolean hasAnimation(String key) {
        return animations.containsKey(key);
    }

    public void dispose() {
        animations.clear();
        stateTimers.clear();
    }
}
