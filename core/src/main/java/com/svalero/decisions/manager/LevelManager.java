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
                decorations.add(new Rectangle(Constants.SCREEN_WIDTH/2f - 120, 160, 40, 450));
                decorations.add(new Rectangle(Constants.SCREEN_WIDTH/2f + 80, 160, 40, 450));
                decorations.add(new Rectangle(Constants.SCREEN_WIDTH/2f - 160, 500, 320, 30));
                decorations.add(new Rectangle(Constants.SCREEN_WIDTH/2f - 200, 580, 400, 45));
                break;
            case 2:
                for (int i = 0; i < 8; i++) {
                    float x = 100 + (i * 200);
                    decorations.add(new Rectangle(x, 150, 25, 750));
                }
                decorations.add(new Rectangle(0, 800, 1600, 15));
                break;
            case 3:
                decorations.add(new Rectangle(100, 0, 150, 700));
                decorations.add(new Rectangle(350, 0, 120, 400));
                decorations.add(new Rectangle(900, 0, 180, 850));
                decorations.add(new Rectangle(1300, 0, 100, 550));
                break;
        }

    }
    private void buildPlatforms(int level) {
        platforms.add(new Rectangle(0, Constants.GROUND_Y - 32, Constants.SCREEN_WIDTH, 32));

        switch (level) {

            case 2:
                platforms.add(new Rectangle(100, Constants.GROUND_Y + 80, 120, 40));
                platforms.add(new Rectangle(580, Constants.GROUND_Y + 80, 120, 40));
                break;
            case 3:
                platforms.add(new Rectangle(0, 100, 400, 40));
                platforms.add(new Rectangle(600, 200, 400, 40));
                platforms.add(new Rectangle(1200, 100, 400, 40));
                break;
            case 4:
                platforms.add(new Rectangle(300, 300, 200, 16));
                break;
        }
    }

    private void spawnEnemies(int level, LevelConfig cfg) {
        float[] xPositions = { 200f, 350f, 500f, 620f, 150f, 450f, 680f, 300f };
        int count = Math.min(cfg.enemyCount, xPositions.length);

        for (int i = 0; i < count; i++) {
            enemies.add(new Enemy(xPositions[i], Constants.GROUND_Y, Decisions.EnemyType.SPIRIT));
        }
        if (level == 1) boss = new Enemy(Constants.SCREEN_WIDTH - 100f, Constants.GROUND_Y, Decisions.EnemyType.SPIRIT);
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
            this.currentNPC = new NPCYuta(50f, Constants.GROUND_Y);
        }
    }

    private void spawnYuji() {
        this.currentNPC = new NPCYuji(400, Constants.GROUND_Y);
    }

    private void spawnLifeItems(int count) {
        float[] xPos = { 120f, 400f, 660f };
        int c = Math.min(count, xPos.length);
        for (int i = 0; i < c; i++) {
            lifeItems.add(new Item(xPos[i], Constants.GROUND_Y + 30, Item.ItemType.LIFE, 30f));
        }
    }


    public boolean isOnPlatform(Rectangle entityBounds, com.badlogic.gdx.math.Vector2 velocity) {
        for (Rectangle p : platforms) {
            if (entityBounds.overlaps(p) && velocity.y <= 0) return true;
        }
        return false;
    }

    public float getPlatformTopY(Rectangle entityBounds, com.badlogic.gdx.math.Vector2 velocity) {
        for (Rectangle p : platforms) {
            if (entityBounds.overlaps(p) && velocity.y <= 0) return p.y + p.height;
        }
        return Constants.GROUND_Y;
    }

    public boolean isLevelComplete() {
        if (currentLevel == 0 || currentLevel == 4) return false;

        for (Enemy e : enemies) if (e.isAlive()) return false;
        if (boss != null && boss.isAlive()) return false;
        return true;
    }

    public boolean isFinalBossLevel() { return currentLevel == 3; }




}
