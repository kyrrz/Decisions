package com.svalero.decisions.manager;

import com.svalero.decisions.util.Constants;
import lombok.Data;
import lombok.Getter;


@Data
public class ConfigurationManager {

    private static ConfigurationManager instance;
    private float masterVolume = 0.5f;
    private float difficultyMultiplier = 1.0f;
    private float enemyDamageMultiplier = 1f;
    private float enemySpeedMultiplier  = 1f;
    private float playerDamageMultiplier= 1f;


    private float musicVolume  = 0.6f;
    private float sfxVolume    = 0.8f;

    public static class LevelConfig {
        public final int    levelNumber;
        public final int    enemyCount;
        public final int    livesAvailable;
        public final boolean hasBoss;
        public final float   platformOffset;

        public LevelConfig(int levelNumber, int enemyCount, int livesAvailable,
                           boolean hasBoss, float platformOffset) {
            this.levelNumber    = levelNumber;
            this.enemyCount     = enemyCount;
            this.livesAvailable = livesAvailable;
            this.hasBoss        = hasBoss;
            this.platformOffset = platformOffset;
        }
    }

    private final LevelConfig[] levels = {
            new LevelConfig(0, 0, 3, false, 0f),
            new LevelConfig(1, 4,  3, false, 0f),
            new LevelConfig(2, 6,  3, false, 200f),
            new LevelConfig(3, 8,  2, true,  400f),
            new LevelConfig(4, 0,  2, false,  400f),
    };

    private ConfigurationManager() {}

    public static ConfigurationManager getInstance() {
        if (instance == null) instance = new ConfigurationManager();
        return instance;
    }

    public LevelConfig getLevelConfig(int level) {
        int idx = Math.max(0, Math.min(level - 1, levels.length - 1));
        return levels[idx];
    }

    public void resetGame() {
        LevelManager.getInstance().loadLevel(0);
    }
}
