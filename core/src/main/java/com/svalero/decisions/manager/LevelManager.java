package com.svalero.decisions.manager;

import com.badlogic.gdx.math.Rectangle;
import com.svalero.decisions.domain.*;
import com.svalero.decisions.manager.ConfigurationManager.LevelConfig;
import com.svalero.decisions.util.Constants;
import com.svalero.decisions.util.Decisions;
import lombok.Data;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Data
@Getter
public class LevelManager {

    private static LevelManager instance;

    private int currentLevel;
    private List<Rectangle> platforms;
    private List<Rectangle> decorations;
    private List<Enemy>     enemies;
    private List<Item>      lifeItems;
    private Enemy           boss;


    private NPC currentNPC;

    private LevelManager() {
        platforms = new ArrayList<>();
        enemies = new ArrayList<>();
        lifeItems = new ArrayList<>();
        decorations = new ArrayList<>();
    }

    public static LevelManager getInstance() {
        if (instance == null) instance = new LevelManager();
        return instance;
    }

    public void loadLevel(int level) {
        currentLevel = level;
        platforms.clear();
        enemies.clear();
        lifeItems.clear();
        decorations.clear();
        boss = null;
        currentNPC = null;

        buildPlatforms(level);
        buildScenary(level);

        if (level == 0) {
            spawnGeto();
        } else if (level == 4) {
            spawnYuji();
        } else {

            LevelConfig cfg = ConfigurationManager.getInstance().getLevelConfig(level);
            spawnEnemies(level, cfg);
            spawnLifeItems(cfg.livesAvailable);
            spawnYuta(level);
        }
    }
    private void buildScenary(int level) {
        switch (level) {
            case 0, 1:
                decorations.add(new Rectangle(Constants.SCREEN_WIDTH/2f - 120, Constants.GROUND_Y, 40, 450));
                decorations.add(new Rectangle(Constants.SCREEN_WIDTH/2f + 80, Constants.GROUND_Y, 40, 450));
                decorations.add(new Rectangle(Constants.SCREEN_WIDTH/2f - 160, 400, 320, 30));
                decorations.add(new Rectangle(Constants.SCREEN_WIDTH/2f - 200, 520, 400, 45));
                break;
            case 2:
                for (int i = 0; i < 8; i++) {
                    float x = 100 + (i * 200);
                    decorations.add(new Rectangle(x, Constants.GROUND_Y, 40, 750));
                }
                decorations.add(new Rectangle(0, 800, 1600, 15));
                break;
            case 3:
                decorations.add(new Rectangle(100, Constants.GROUND_Y, 150, 700));
                decorations.add(new Rectangle(350, Constants.GROUND_Y, 120, 400));
                decorations.add(new Rectangle(900, Constants.GROUND_Y, 180, 850));
                decorations.add(new Rectangle(1300, Constants.GROUND_Y, 100, 550));
                break;
            case 4:
                float jailX = 700;
                float jailY = 450;
                float jailW = 400;
                float jailH = 250;
                decorations.add(new Rectangle(jailX, jailY, jailW, jailH));

                decorations.add(new Rectangle(jailX - 20, jailY + jailH, jailW + 40, 20));
                for (int i = 0; i <= 6; i++) {
                    decorations.add(new Rectangle(jailX + (i * 65), jailY, 10, jailH));
                }
                decorations.add(new Rectangle(100, 0, 150, 800));
                break;

        }

    }
    private void buildPlatforms(int level) {
        platforms.add(new Rectangle(0, Constants.GROUND_Y - 32, Constants.SCREEN_WIDTH, 32));

        switch (level) {

            case 2:
                platforms.add(new Rectangle(300, Constants.GROUND_Y + 100, 120, 40));
                platforms.add(new Rectangle(5000, Constants.GROUND_Y + 100, 120, 40));
                break;
            case 3:
                platforms.add(new Rectangle(0, 200, 400, 40));
                platforms.add(new Rectangle(600, 400, 400, 40));
                platforms.add(new Rectangle(1200, 600, 400, 40));
                break;
            case 4:
                platforms.add(new Rectangle(300, 200, 200, 16));
                platforms.add(new Rectangle(450, 400, 150, 16));
                platforms.add(new Rectangle(700, 450, 400, 20));
                break;
        }
    }

    private void spawnEnemies(int level, LevelConfig cfg) {
        float[] xPositions = { 400f, 350f, 500f, 620f, 150f, 450f, 680f, 700f};
        int count = Math.min(cfg.enemyCount, xPositions.length);

        for (int i = 0; i < count; i++) {
            enemies.add(new Enemy(xPositions[i], Constants.GROUND_Y, Decisions.EnemyType.SPIRIT));
        }
        if (level == 1) boss = new Enemy(Constants.SCREEN_WIDTH - 600f, Constants.GROUND_Y, Decisions.EnemyType.SPIRIT);
        if (level == 2) {
            boss = new Enemy(Constants.SCREEN_WIDTH - 100f, Constants.GROUND_Y, Decisions.EnemyType.TOJI);
        } else if (level == 3) {
            boss = new Enemy(Constants.SCREEN_WIDTH - 150f, Constants.GROUND_Y, Decisions.EnemyType.SUKUNA);
        }
    }

    private void spawnGeto() {
        this.currentNPC = new NPCGeto(200, Constants.GROUND_Y);
    }

    private void spawnYuta(int level) {
        if (level == 2) {
            this.currentNPC = new NPCYuta(250f, Constants.GROUND_Y);
        }
    }

    private void spawnYuji() {
        this.currentNPC = new NPCYuji(900, 470);
    }

    private void spawnLifeItems(int count) {
        float[] xPos = { 120f, 400f, 660f };
        int c = Math.min(count, xPos.length);
        for (int i = 0; i < c; i++) {
            lifeItems.add(new Item(xPos[i], Constants.GROUND_Y + 30, Item.ItemType.LIFE, 30f));
        }
    }

    public boolean isLevelComplete() {
        if (currentLevel == 0 || currentLevel == 4) return false;

        for (Enemy e : enemies) if (e.isAlive()) return false;
        if (boss != null && boss.isAlive()) return false;
        return true;
    }

    public boolean isFinalBossLevel() { return currentLevel == 3; }

}
