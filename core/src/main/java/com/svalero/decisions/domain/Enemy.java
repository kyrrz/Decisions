package com.svalero.decisions.domain;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.svalero.decisions.manager.ConfigurationManager;
import com.svalero.decisions.manager.ResourceManager;
import com.svalero.decisions.util.Constants;
import com.svalero.decisions.util.Decisions.Direction;
import com.svalero.decisions.util.Decisions.EnemyState;
import com.svalero.decisions.util.Decisions.EnemyType;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
@Getter
public class Enemy extends Character {

    private final EnemyType type;
    private EnemyState state;
    private float patrolLeft, patrolRight;
    private List<Item> droppedItems;
    private boolean dropped;
    private float hurtTimer;
    private boolean isBoss;
    private float knockbackTimer;


    private float teleportCooldown;
    private float skillTimer;
    private float meleeAttackCooldown;

    private Rectangle slashHitbox;
    private float slashCooldown;
    private float stateTime = 0f;
    public Enemy(float x, float y, EnemyType type) {
        super(x, y, widthFor(type), heightFor(type), hpFor(type));
        this.type = type;
        this.isBoss = (type == EnemyType.SUKUNA || type == EnemyType.TOJI);
        this.patrolLeft = x - 120f;
        this.patrolRight = x + 120f;
        this.state = EnemyState.PATROL;
        this.droppedItems = new ArrayList<>();
        this.slashHitbox = new Rectangle(0,0,0,0);

        this.teleportCooldown = Constants.TOJI_TELEPORT_CD;
        this.slashCooldown = Constants.SUKUNA_SLASH_CD;
    }

    private static float widthFor(EnemyType t)  { return (t == EnemyType.TOJI) ? Constants.TOJI_WIDTH : (t == EnemyType.SUKUNA ? Constants.SUKUNA_WIDTH : Constants.ENEMY_WIDTH); }
    private static float heightFor(EnemyType t) { return (t == EnemyType.TOJI) ? Constants.TOJI_HEIGHT : (t == EnemyType.SUKUNA ? Constants.SUKUNA_HEIGHT : Constants.ENEMY_HEIGHT); }
    private static float hpFor(EnemyType t)     { return (t == EnemyType.TOJI) ? Constants.TOJI_HP : (t == EnemyType.SUKUNA ? Constants.SUKUNA_HP : Constants.ENEMY_HP); }

    @Override
    public void update(float delta) {
        stateTime += delta;
        if (!alive) {
            if (!dropped) dropItems();
            return;
        }

        if (hurtTimer > 0) hurtTimer -= delta;
        if (meleeAttackCooldown > 0) meleeAttackCooldown -= delta;
        if (knockbackTimer > 0) knockbackTimer -= delta;
        applyGravity(delta);
    }

    public void updateAI(float delta, Player player, List<Enemy> allEnemies) {
        if (!alive || knockbackTimer > 0) return;

        float dist = Math.abs(player.getPosition().x - position.x);


        if (state == EnemyState.TELEPORT_START || state == EnemyState.STAB ||
                state == EnemyState.SLASH_WINDUP || state == EnemyState.SLASH_ACTIVE) {
            handleSpecialStates(delta, player);
            return;
        }

        if (type == EnemyType.TOJI && dist > 150f && teleportCooldown <= 0) {
            startTeleport();
            return;
        }

        if (type == EnemyType.SUKUNA && dist < 400f && slashCooldown <= 0) {
            startSukunaSlash(player);
            return;
        }


        teleportCooldown -= delta;
        slashCooldown -= delta;

        if (dist < 350f) state = EnemyState.CHASE;
        else state = EnemyState.PATROL;

        if (state == EnemyState.PATROL) doPatrol(delta);
        else doChase(delta, player);

        if (player.isDomainActive()) {
            stateTime += delta;
            applyGravity(delta);
            return;
        }
        avoidStacking(allEnemies);
    }
    public void applyKnockback(float forceX, float forceY) {
        this.velocity.x = forceX;
        this.velocity.y = forceY;
        this.knockbackTimer = 1f;
        this.onGround = false;
    }

    private void handleSpecialStates(float delta, Player player) {
        skillTimer -= delta;
        if (skillTimer <= 0) {
            if (state == EnemyState.TELEPORT_START) {

                float offset = (player.getFacing() == Direction.RIGHT) ? -50f : 50f;
                position.x = player.getPosition().x + offset;
                position.y = player.getPosition().y;
                syncBounds();
                state = EnemyState.STAB;
                skillTimer = Constants.TOJI_STAB_DURATION;
            }
            else if (state == EnemyState.STAB) {
                state = EnemyState.CHASE;
                teleportCooldown = Constants.TOJI_TELEPORT_CD;
            }
            else if (state == EnemyState.SLASH_WINDUP) {

                state = EnemyState.SLASH_ACTIVE;
                skillTimer = 0.5f;

            }
            else if (state == EnemyState.SLASH_ACTIVE) {
                state = EnemyState.CHASE;
                slashCooldown = Constants.SUKUNA_SLASH_CD;
                slashHitbox.set(0,0,0,0);
            }
        }
    }

    private void startTeleport() {
        state = EnemyState.TELEPORT_START;
        skillTimer = 0.3f;
    }

    private void startSukunaSlash(Player player) {
        state = EnemyState.SLASH_WINDUP;
        skillTimer = Constants.SUKUNA_SLASH_WARNING;
        float targetY = player.getPosition().y;
        slashHitbox.set(0, targetY, Constants.SCREEN_WIDTH, Constants.SUKUNA_SLASH_HEIGHT);
    }

    private void doPatrol(float delta) {
        float speed = isBoss ? Constants.SUKUNA_SPEED : Constants.ENEMY_SPEED;
        if (facing == Direction.RIGHT) {
            position.x += speed * delta;
            if (position.x >= patrolRight) facing = Direction.LEFT;
        } else {
            position.x -= speed * delta;
            if (position.x <= patrolLeft) facing = Direction.RIGHT;
        }
        syncBounds();
    }

    private void doChase(float delta, Player player) {
        float speed = (type == EnemyType.SUKUNA) ? Constants.SUKUNA_SPEED : (type == EnemyType.TOJI ? Constants.TOJI_SPEED : Constants.ENEMY_SPEED);
        facing = (player.getPosition().x > position.x) ? Direction.RIGHT : Direction.LEFT;
        position.x += (facing == Direction.RIGHT ? speed : -speed) * delta;
        syncBounds();
    }

    private void avoidStacking(List<Enemy> allEnemies) {
        for (Enemy other : allEnemies) {
            if (other == this || !other.alive) continue;
            if (this.bounds.overlaps(other.bounds)) {
                float push = 1f;
                if (this.position.x < other.position.x) this.position.x -= push;
                else this.position.x += push;
            }
        }
    }

    public boolean canAttackMelee() {
        if (meleeAttackCooldown <= 0) {
            meleeAttackCooldown = 1.5f;
            return true;
        }
        return false;
    }

    public float getMeleeDamage() {
        if (state == EnemyState.STAB) return Constants.TOJI_STAB_DAMAGE;
        if (state == EnemyState.SLASH_ACTIVE) return Constants.SUKUNA_SLASH_DAMAGE;
        return isBoss ? 15f : 10f;
    }

    public void attack(Player player) {
        if (canAttackMelee()) {

            float dmgMul = ConfigurationManager.getInstance().getDifficultyMultiplier();
            float damage = getMeleeDamage() * dmgMul;
            player.takeDamage(damage);

        }
    }

    @Override
    public void render(SpriteBatch batch) {
        if (!alive) return;
        String key;
         if (type == EnemyType.SUKUNA){ key = ResourceManager.SPR_SUKUNA; }
        else if (type == EnemyType.TOJI) { key = ResourceManager.SPR_TOJI; } else  { key = ResourceManager.SPR_SPIRIT; }
        TextureRegion region = ResourceManager.getInstance().getRegion(key);

        if (region != null) {
            if (facing == Direction.LEFT && !region.isFlipX()) region.flip(true, false);
            if (facing == Direction.RIGHT && region.isFlipX()) region.flip(true, false);

            if (state == EnemyState.SLASH_WINDUP) batch.setColor(Color.ORANGE);
            else if (state == EnemyState.SLASH_ACTIVE || state == EnemyState.STAB) batch.setColor(Color.RED);
            else if (state == EnemyState.TELEPORT_START) batch.setColor(1, 1, 1, 0.4f);

            batch.draw(region, position.x, position.y, bounds.width, bounds.height);
            batch.setColor(Color.WHITE);
        }
    }

    public void renderProjectiles(ShapeRenderer shape) {
        if (state == EnemyState.SLASH_WINDUP) {

            shape.setColor(new Color(1, 0, 0, 0.4f));
            shape.rect(0, position.y, Constants.SCREEN_WIDTH, Constants.SUKUNA_SLASH_HEIGHT);
        } else if (state == EnemyState.SLASH_ACTIVE) {

            shape.setColor(Color.CYAN);
            shape.rect(0, position.y, Constants.SCREEN_WIDTH, Constants.SUKUNA_SLASH_HEIGHT);
        }
    }

    private void dropItems() {
        dropped = true;
        if (isBoss) return;
        for (int i = 0; i < 3; i++) {
            droppedItems.add(new Item(position.x + (i*15), position.y + 20, Item.ItemType.CURSED_ENERGY, Constants.CE_ORB_VALUE));
        }
    }

    @Override public void takeDamage(float amount) { super.takeDamage(amount); hurtTimer = 0.15f; }



}


