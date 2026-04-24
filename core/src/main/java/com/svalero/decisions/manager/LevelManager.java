package com.svalero.decisions.manager;

import com.badlogic.gdx.math.Rectangle;
import com.svalero.decisions.domain.Enemy;
import com.svalero.decisions.domain.Item;
import com.svalero.decisions.domain.NPC;
import com.svalero.decisions.manager.ConfigurationManager.LevelConfig;
import com.svalero.decisions.util.Constants;
import com.svalero.decisions.util.Decisions;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
@Data
public class LevelManager {

    private static LevelManager instance;

    private int currentLevel;
    private List<Rectangle> platforms;
    private List<Enemy>     enemies;
    private List<Item>      lifeItems;
    private Enemy           boss;
    private NPC             yuta, geto, yuji;


    private LevelManager() {
        platforms = new ArrayList<>();
        enemies = new ArrayList<>();
        lifeItems = new ArrayList<>();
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
        boss = null;
        yuta = null;
        if (level == 0) {
            spawnGeto();
        } else if (level == 4) {
            spawnYuji();
        } else {
            LevelConfig cfg = ConfigurationManager.getInstance().getLevelConfig(level);

            buildPlatforms(level);
            spawnEnemies(level, cfg);
            spawnLifeItems(cfg.livesAvailable);
            spawnYuta(level);
        }
    }


    private void buildPlatforms(int level) {
        platforms.add(new Rectangle(0, Constants.GROUND_Y - 16, Constants.SCREEN_WIDTH, 16));

        switch (level) {
            case 0:
                platforms.add(new Rectangle(0, Constants.GROUND_Y - 16, Constants.SCREEN_WIDTH, 16));
                break;
            case 1:
                platforms.add(new Rectangle(150, 160, 120, 16));
                platforms.add(new Rectangle(350, 220, 120, 16));
                platforms.add(new Rectangle(550, 160, 120, 16));
                platforms.add(new Rectangle(250, 300, 100, 16));
                break;
            case 2:
                platforms.add(new Rectangle(100, 150, 100, 16));
                platforms.add(new Rectangle(280, 200, 130, 16));
                platforms.add(new Rectangle(480, 260, 100, 16));
                platforms.add(new Rectangle(620, 180, 120, 16));
                platforms.add(new Rectangle(200, 330, 90,  16));
                platforms.add(new Rectangle(400, 330, 90,  16));
                break;
            case 3: 
                platforms.add(new Rectangle(80,  170, 140, 16));
                platforms.add(new Rectangle(320, 240, 160, 16));
                platforms.add(new Rectangle(580, 170, 140, 16));
                platforms.add(new Rectangle(200, 340, 120, 16));
                platforms.add(new Rectangle(460, 340, 120, 16));
                break;
            case 4:
                platforms.add(new Rectangle(80,  170, 140, 16));
                break;
        }
    }

    private void spawnEnemies(int level, LevelConfig cfg) {
        float[] xPositions = { 200f, 350f, 500f, 620f, 150f, 450f, 680f, 300f };
        int count = Math.min(cfg.enemyCount, xPositions.length);
        for (int i = 0; i < count; i++) {
            enemies.add(new Enemy(xPositions[i], Constants.GROUND_Y, Decisions.EnemyType.SPIRIT));
        }
        switch (level) {
            case 2:
                boss = new Enemy(Constants.SCREEN_WIDTH / 2f - 24f, Constants.GROUND_Y, Decisions.EnemyType.TOJI);
                break;
                case 3:
                    boss = new Enemy(Constants.SCREEN_WIDTH / 2f - 32f, Constants.GROUND_Y, Decisions.EnemyType.SUKUNA);
                    break;
        }
    }

    private void spawnYuta(int level) {
        if (level == 2){
            yuta = new NPC(680f, Constants.GROUND_Y);
        }
    }
    private void spawnGeto() {
        this.geto = new NPC(200, Constants.GROUND_Y);
        this.geto.setDialogue("Gojo, Sukuna tiene a Itadori. Debes ir al nivel 3 y rescatarlo.");
    }

    private void spawnYuji() {
        this.yuji = new NPC(300, Constants.GROUND_Y);
        this.yuji.setDialogue("¡Gracias Gojo! Por rescatarme, tu energía maldita ha aumentado al máximo.");
    }

    private void spawnLifeItems(int count) {
        float[] xPos = { 120f, 400f, 660f };
        int c = Math.min(count, xPos.length);
        for (int i = 0; i < c; i++) {
            lifeItems.add(new Item(xPos[i], Constants.GROUND_Y + 30, Item.ItemType.LIFE, 30f));
        }
    }

    public boolean isOnPlatform(com.badlogic.gdx.math.Rectangle entityBounds,
                                com.badlogic.gdx.math.Vector2   velocity) {
        for (Rectangle p : platforms) {
            if (entityBounds.overlaps(p) && velocity.y <= 0) {
                return true;
            }
        }
        return false;
    }

    public float getPlatformTopY(com.badlogic.gdx.math.Rectangle entityBounds,
                                 com.badlogic.gdx.math.Vector2   velocity) {
        for (Rectangle p : platforms) {
            if (entityBounds.overlaps(p) && velocity.y <= 0) {
                return p.y + p.height;
            }
        }
        return Constants.GROUND_Y;
    }

    public boolean isLevelComplete() {
        for (Enemy e : enemies) if (e.isAlive()) return false;
        if (boss != null && boss.isAlive()) return false;
        return true;
    }

    public boolean isFinalBossLevel() { return currentLevel == ConfigurationManager.getInstance().getTotalLevels(); }



    public int getTotalLevels()  { return ConfigurationManager.getInstance().getTotalLevels(); }
}
