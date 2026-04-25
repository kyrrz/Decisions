package com.svalero.decisions.manager;

import com.badlogic.gdx.math.MathUtils;

public class AnimationManager {

    public static float getIdleBob(float stateTime) {
        return MathUtils.sin(stateTime * 3f) * 5f;
    }
    public static float getWalkRotation(float stateTime) {
        return MathUtils.sin(stateTime * 10f) * 5f;
    }

    public static float getAttackScale(float skillTimer) {
        return 1.0f + (skillTimer * 0.2f);
    }
}
