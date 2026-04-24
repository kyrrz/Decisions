package com.svalero.decisions.manager;

import com.badlogic.gdx.math.Rectangle;
import com.svalero.decisions.domain.Enemy;

import com.svalero.decisions.domain.Item;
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
        if (!player.isAlive() && player.getLives() <= 0) return GameState.GAME_OVER;

        List<Enemy> enemies   = levelMgr.getEnemies();
        Enemy       boss      = levelMgr.getBoss();

        for (Enemy e : enemies) {
            e.update(delta);
            e.updateAI(delta, player, enemies);
        }
        if (boss != null) {
            boss.update(delta);
            boss.updateAI(delta, player, enemies);
        }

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



    private void checkCollisions(Player player, LevelManager levelMgr) {
        List<Enemy> enemies = levelMgr.getEnemies();
        Enemy boss = levelMgr.getBoss();
        float dmgMul = ConfigurationManager.getInstance().getEnemyDamageMultiplier();


        List<Enemy> allEnemies = new ArrayList<>(enemies);
        if (boss != null) allEnemies.add(boss);

        for (Enemy e : allEnemies) {
            if (!e.isAlive()) continue;

            if (e.getSlashHitbox().width > 0 && e.getSlashHitbox().overlaps(player.getBounds())) {
                if (e.canAttackMelee()) {
                    player.takeDamage(e.getMeleeDamage() * dmgMul);
                }
            }

            if (e.getBounds().overlaps(player.getBounds())) {
                if (e.canAttackMelee()) {
                    player.takeDamage(e.getMeleeDamage() * dmgMul);
                }
            }
            if (e.getType() == EnemyType.SUKUNA && e.getState() == EnemyState.SLASH_ACTIVE) {
                if (e.getSlashHitbox().overlaps(player.getBounds())) {
                    if (player.getInvincibilityTimer() <= 0) {
                        player.takeDamage(Constants.SUKUNA_SLASH_DAMAGE);
                    }
                }
            }
        }

        resolvePlatformCollision(player, levelMgr.getPlatforms());
        for (Enemy e : enemies) resolvePlatformCollision(e, levelMgr.getPlatforms());
        if (boss != null)       resolvePlatformCollision(boss, levelMgr.getPlatforms());

        handlePlayerProjectiles(player, enemies, boss);
        handleEnemyProjectiles(player, enemies, boss);
        collectDroppedOrbs(player, enemies);
        collectLifeItems(player, levelMgr.getLifeItems());
    }
    private void resolvePlatformCollision(com.svalero.decisions.domain.Character entity,
                                          List<Rectangle> platforms) {
        Rectangle eb = entity.getBounds();
        for (Rectangle p : platforms) {
            if (eb.overlaps(p) && entity.getPosition().y + eb.height * 0.3f > p.y) {
                entity.getPosition().y = p.y + p.height;
                entity.getVelocity().y  = 0;
                entity.setOnGround(true);
                entity.syncBounds();
            }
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
