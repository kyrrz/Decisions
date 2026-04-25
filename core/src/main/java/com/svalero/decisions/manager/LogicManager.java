package com.svalero.decisions.manager;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Rectangle;
import com.svalero.decisions.domain.Enemy;

import com.svalero.decisions.domain.Item;
import com.svalero.decisions.domain.NPCGeto;
import com.svalero.decisions.domain.Player;
import com.svalero.decisions.domain.Player.PlayerProjectile;
import com.svalero.decisions.util.Constants;

import com.svalero.decisions.util.Decisions.GameState;
import com.svalero.decisions.util.Decisions.AttackType;
import com.svalero.decisions.util.Decisions.EnemyState;
import com.svalero.decisions.util.Decisions.EnemyType;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;
@Data
public class LogicManager {

    private static LogicManager instance;

    private LogicManager() {}

    public static LogicManager getInstance() {
        if (instance == null) instance = new LogicManager();
        return instance;
    }

    public GameState update(float delta, Player player, LevelManager levelMgr) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.R)){
            restartGame(player, levelMgr);
            return GameState.PLAYING;
        };
        if (!player.isAlive() && player.getLives() <= 0) return GameState.GAME_OVER;
        List<Enemy> enemies   = levelMgr.getEnemies();
        Enemy       boss      = levelMgr.getBoss();
        boolean shouldFreeze = player.isDomainActive();
        for (Enemy e : enemies) {
            e.setFrozen(shouldFreeze);
        }
        if (boss != null) {
            boss.setFrozen(shouldFreeze);
        }
        if (!shouldFreeze) {
            for (Enemy e : enemies) {
            e.update(delta);
            e.updateAI(delta, player, enemies);
        }
            if (boss != null) {
                boss.update(delta);
                boss.updateAI(delta, player, enemies);
            }}


        checkCollisions(player, LevelManager.getInstance());
        collectDroppedOrbs(player, enemies);
        collectLifeItems(player, levelMgr.getLifeItems());


        if (levelMgr.isLevelComplete()) {
            if (levelMgr.isFinalBossLevel()) return GameState.VICTORY;
            return GameState.PLAYING;
        }
        if (levelMgr.getCurrentNPC() != null) {
            levelMgr.getCurrentNPC().update(delta, player);
        }
        return GameState.PLAYING;
    }

    private void restartGame(Player player, LevelManager levelMgr) {

        player.setLives(Constants.PLAYER_MAX_LIVES);
        player.setHp(Constants.PLAYER_MAX_HP);
        player.setCursedEnergy(0);
        player.setAlive(true);
        player.getPosition().set(10,10);
        player.getVelocity().set(0,0);

        levelMgr.loadLevel(0);
        levelMgr.setCurrentLevel(0);



        System.out.println("Partida Reiniciada");
    }

    public void checkCollisions(Player player, LevelManager levelMgr) {
        List<Enemy> enemies = levelMgr.getEnemies();
        Enemy boss = levelMgr.getBoss();

        List<Enemy> allEnemies = new ArrayList<>(enemies);
        if (boss != null) allEnemies.add(boss);

        for (Enemy e : allEnemies) {
            if (!e.isAlive()) continue;

            boolean hitByBody = e.getBounds().overlaps(player.getBounds());
            boolean hitBySkill = (e.getSlashHitbox().width > 0 && e.getSlashHitbox().overlaps(player.getBounds()));

            if (hitByBody || hitBySkill) {
                e.attack(player);
            }
        }

        resolvePlatformCollision(player, levelMgr.getPlatforms());
        for (Enemy e : allEnemies) resolvePlatformCollision(e, levelMgr.getPlatforms());

        handlePlayerProjectiles(player, enemies, boss);
        handleEnemyProjectiles(player, enemies, boss);
        collectDroppedOrbs(player, enemies);
        collectLifeItems(player, levelMgr.getLifeItems());
    }
    private void resolvePlatformCollision(com.svalero.decisions.domain.Character entity, List<Rectangle> platforms) {
        Rectangle eb = entity.getBounds();
        boolean foundGround = false;
        float footLevel = entity.getPosition().y;

        for (Rectangle p : platforms) {
            boolean insideHorizontal = eb.x + eb.width > p.x && eb.x < p.x + p.width;
            if (entity.getVelocity().y <= 0) {
                if (insideHorizontal && footLevel >= p.y + p.height / 2f && footLevel <= p.y + p.height) {

                    entity.getPosition().y = p.y + p.height;
                    entity.getVelocity().y = 0;
                    entity.setOnGround(true);
                    entity.syncBounds();
                    foundGround = true;
                    break;
                }
            }
        }

        if (!foundGround) {
            entity.setOnGround(false);
        }
    }

    private void handlePlayerProjectiles(Player player, List<Enemy> enemies, Enemy boss) {
        List<Enemy> all = new ArrayList<>(enemies);
        if (boss != null) all.add(boss);

        for (PlayerProjectile p : player.getProjectiles()) {
            if (!p.active) continue;

            for (Enemy e : all) {
                if (!e.isAlive()) continue;

                if (p.bounds.overlaps(e.getBounds())) {
                    e.takeDamage(p.damage);

                    if (p.type == AttackType.RED) {
                        e.takeDamage(p.damage);
                        float dir = (p.vel.x > 0) ? 1 : -1;
                        e.applyKnockback(dir * 800f, 300f);
                        p.active = false;
                    }
                    else if (p.type == AttackType.BLUE) {
                        p.active = false;
                    }
                    else if (p.type == AttackType.PURPLE) {
                        float finalDamage = player.isDomainActive() ? p.damage * 2 : p.damage;
                        e.takeDamage(finalDamage  * 60);
                    }
                }
            }
        }
    }

    private void handleEnemyProjectiles(Player player, List<Enemy> enemies, Enemy boss) {
        float dmgMul = ConfigurationManager.getInstance().getEnemyDamageMultiplier();

        List<Enemy> all = new ArrayList<>(enemies);
        if (boss != null) all.add(boss);

        for (Enemy e : all) {
            if (!e.isAlive()) continue;

            if (e.getBounds().overlaps(player.getBounds())) {
                player.takeDamage(5f * dmgMul * 0.016f);
            }
        }
    }

    private void collectDroppedOrbs(Player player, List<Enemy> enemies) {
        for (Enemy e : enemies) {
            for (Item orb : e.getDroppedItems()) {
                if (!orb.isCollected() && orb.getBounds().overlaps(player.getBounds())) {
                    player.collectItem(orb);
                }
                orb.update(0.016f);
            }
        }
    }

    private void collectLifeItems(Player player, List<Item> lifeItems) {
        for (Item item : lifeItems) {
            if (!item.isCollected()) {
                item.update(0.016f);
                if (item.getBounds().overlaps(player.getBounds())) {
                    player.collectItem(item);
                }
            }
        }
    }
}
