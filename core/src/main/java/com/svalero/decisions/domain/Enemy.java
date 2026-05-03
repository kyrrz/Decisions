package com.svalero.decisions.domain;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.svalero.decisions.manager.AnimationManager;
import com.svalero.decisions.manager.AudioManager;
import com.svalero.decisions.manager.ConfigurationManager;
import com.svalero.decisions.manager.ResourceManager;
import com.svalero.decisions.util.Constants;
import com.svalero.decisions.util.Decisions.Direction;
import com.svalero.decisions.util.Decisions.EnemyState;
import com.svalero.decisions.util.Decisions.EnemyType;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Enemy extends Character {

    private final String entityId;
    private static int   instanceCounter = 0;
    private final EnemyType type;
    private EnemyState state;
    private String lastAnimKey = "";

    private float patrolLeft, patrolRight;
    private List<Item> droppedItems;
    private boolean dropped;
    private float hurtTimer;
    private boolean isBoss;
    private float knockbackTimer;
    private boolean frozen = false;

    private float teleportCooldown;
    private float skillTimer;
    private float meleeAttackCooldown;
    private float activationTimer = 0f;

    private Rectangle slashHitbox;
    private float slashCooldown;

    public Enemy(float x, float y, EnemyType type) {
        super(x, y, widthFor(type), heightFor(type), hpFor(type));
        this.entityId     = type.name().toLowerCase() + "_" + (instanceCounter++);
        this.type         = type;
        this.isBoss       = (type == EnemyType.SUKUNA || type == EnemyType.TOJI);
        this.patrolLeft   = x - 120f;
        this.patrolRight  = x + 120f;
        this.state        = EnemyState.PATROL;
        this.droppedItems = new ArrayList<>();
        this.slashHitbox  = new Rectangle(0, 0, 0, 0);
        this.teleportCooldown = Constants.TOJI_TELEPORT_CD;
        this.slashCooldown    = Constants.SUKUNA_SLASH_CD;

    }

    private static float widthFor(EnemyType t)  { return t == EnemyType.TOJI ? Constants.TOJI_WIDTH   : t == EnemyType.SUKUNA ? Constants.SUKUNA_WIDTH  : Constants.ENEMY_WIDTH;  }
    private static float heightFor(EnemyType t) { return t == EnemyType.TOJI ? Constants.TOJI_HEIGHT  : t == EnemyType.SUKUNA ? Constants.SUKUNA_HEIGHT : Constants.ENEMY_HEIGHT; }
    private static float hpFor(EnemyType t)     { return t == EnemyType.TOJI ? Constants.TOJI_HP      : t == EnemyType.SUKUNA ? Constants.SUKUNA_HP     : Constants.ENEMY_HP;     }

    @Override
    public void update(float delta) {
        if (!alive) { if (!dropped) dropItems(); return; }
        if (frozen) return ;
        if (activationTimer > 0) {
            activationTimer -= delta;
            AnimationManager.getInstance().update(entityId, delta);
            return;
        }
        if (hurtTimer           > 0) hurtTimer           -= delta;
        if (meleeAttackCooldown > 0) meleeAttackCooldown -= delta;
        if (knockbackTimer      > 0) knockbackTimer      -= delta;
        applyGravity(delta);

        AnimationManager.getInstance().update(entityId, delta);
    }

    public void updateAI(float delta, Player player, List<Enemy> allEnemies) {
        if (!alive || knockbackTimer > 0 || activationTimer > 0) return;

        float dist = Math.abs(player.getPosition().x - position.x);

        if (state == EnemyState.TELEPORT_START || state == EnemyState.STAB ||
                state == EnemyState.SLASH_WINDUP  || state == EnemyState.SLASH_ACTIVE || state == EnemyState.SPIRIT_BOMB) {
            handleSpecialStates(delta, player);
            return;
        }

        if (type == EnemyType.TOJI   && dist > 150f && teleportCooldown <= 0) { startTeleport(); return; }
        if (type == EnemyType.SUKUNA && dist < 400f && slashCooldown    <= 0) { startSukunaSlash(player); return; }
        if (type == EnemyType.SPIRIT && dist < 100f && meleeAttackCooldown <= 0) { startSpiritBomb(); return; }
        teleportCooldown -= delta;
        slashCooldown    -= delta;

        if (dist < 350f) state = EnemyState.CHASE;
        else             state = EnemyState.PATROL;

        if (state == EnemyState.PATROL) doPatrol(delta);
        else                            doChase(delta, player);

        avoidStacking(allEnemies);
    }

    private void startSpiritBomb() {
        state = EnemyState.SPIRIT_BOMB;
        skillTimer = 1.15f;
        velocity.x = 0;
        AnimationManager.getInstance().resetTimer(entityId);

    }


    public void applyKnockback(float forceX, float forceY) {
        this.velocity.x   = forceX;
        this.velocity.y   = forceY;
        this.knockbackTimer = 1f;
        this.onGround     = false;
    }

    private void handleSpecialStates(float delta, Player player) {
        skillTimer -= delta;

        if (type == EnemyType.SUKUNA && state == EnemyState.SLASH_WINDUP) {
            if (skillTimer > 0.5f) {
            slashHitbox.set(0, player.getPosition().y, Constants.SCREEN_WIDTH, Constants.SUKUNA_SLASH_HEIGHT);
            }
        }
        if (skillTimer <= 0) {
            if (state == EnemyState.SPIRIT_BOMB) {
                float jumpForce = 400f;
                velocity.x = (facing == Direction.RIGHT) ? jumpForce : -jumpForce;
                state = EnemyState.CHASE;
                meleeAttackCooldown = 2.0f;
                return;
            }
            if (state == EnemyState.TELEPORT_START) {
                float offset = (player.getFacing() == Direction.RIGHT) ? -50f : 50f;
                position.x = player.getPosition().x + offset;
                position.y = player.getPosition().y;
                syncBounds();
                state      = EnemyState.STAB;
                skillTimer = Constants.TOJI_STAB_DURATION;
                AnimationManager.getInstance().resetTimer(entityId);

            } else if (state == EnemyState.STAB) {
                state = EnemyState.CHASE;
                teleportCooldown = Constants.TOJI_TELEPORT_CD;

            } else if (state == EnemyState.SLASH_WINDUP) {
                state = EnemyState.SLASH_ACTIVE;
                skillTimer = 0.4f;
                AnimationManager.getInstance().resetTimer(entityId);

            } else if (state == EnemyState.SLASH_ACTIVE) {
                state = EnemyState.CHASE;
                slashCooldown = Constants.SUKUNA_SLASH_CD;
                slashHitbox.set(0, 0, 0, 0);
            }
        }
    }

    private void startTeleport() {
        state = EnemyState.TELEPORT_START; skillTimer = 0.3f;
        AnimationManager.getInstance().resetTimer(entityId);
        AudioManager.getInstance().playSound("toji_attack");
    }

    private void startSukunaSlash(Player player) {
        state = EnemyState.SLASH_WINDUP;
        skillTimer = Constants.SUKUNA_SLASH_WARNING;
        slashHitbox.set(0, player.getPosition().y, Constants.SCREEN_WIDTH, Constants.SUKUNA_SLASH_HEIGHT);
        AnimationManager.getInstance().resetTimer(entityId);
        AudioManager.getInstance().playSound("sukuna_attack");

    }

    private void doPatrol(float delta) {
        float speed = isBoss ? Constants.SUKUNA_SPEED : Constants.ENEMY_SPEED;
        if (facing == Direction.RIGHT) { position.x += speed * delta; if (position.x >= patrolRight) facing = Direction.LEFT; }
        else                           { position.x -= speed * delta; if (position.x <= patrolLeft)  facing = Direction.RIGHT; }
        syncBounds();
    }

    private void doChase(float delta, Player player) {
        float speed = type == EnemyType.SUKUNA ? Constants.SUKUNA_SPEED : type == EnemyType.TOJI ? Constants.TOJI_SPEED : Constants.ENEMY_SPEED;
        facing = player.getPosition().x > position.x ? Direction.RIGHT : Direction.LEFT;
        position.x += (facing == Direction.RIGHT ? speed : -speed) * delta;
        syncBounds();
    }

    private void avoidStacking(List<Enemy> all) {
        for (Enemy o : all) {
            if (o == this || !o.alive) continue;
            if (this.bounds.overlaps(o.bounds)) {
                float push = 1.5f;
                if (this.position.x < o.position.x) this.position.x -= push; else this.position.x += push;
            }
        }
    }

    public boolean canAttackMelee() {
        if (meleeAttackCooldown <= 0) { meleeAttackCooldown = 1.5f; return true; }
        return false;
    }

    public float getMeleeDamage() {
        if (state == EnemyState.STAB)         return Constants.TOJI_STAB_DAMAGE;
        if (state == EnemyState.SLASH_ACTIVE)  return Constants.SUKUNA_SLASH_DAMAGE;
        if (state == EnemyState.SPIRIT_BOMB)  return Constants.ENEMY_DAMAGE;
        return isBoss ? 15f : 10f;
    }

    private void dropItems() {
        dropped = true;
        if (isBoss) return;
        for (int i = 0; i < 3; i++)
            droppedItems.add(new Item(position.x + i * 15, position.y + 20, Item.ItemType.CURSED_ENERGY, Constants.CE_ORB_VALUE));
    }

    @Override
    public void takeDamage(float amount) {
        super.takeDamage(amount); hurtTimer = 0.15f;
    }

    @Override
    public void render(SpriteBatch batch) {
        if (!alive) return;

        String animKey = resolveAnimKey();
        resetTimerIfAnimChanged(animKey);
        AnimationManager am = AnimationManager.getInstance();

        if (!am.hasAnimation(animKey)) return;

        TextureRegion frame = am.getFrame(animKey, entityId);
        if (frame == null) return;
        if (frozen) batch.setColor(0.2f, 0.2f, 1f, 1f);
        else if (state == EnemyState.SLASH_WINDUP) batch.setColor(Color.ORANGE);
        else if (state == EnemyState.SLASH_ACTIVE || state == EnemyState.STAB) batch.setColor(Color.RED);
        else if (state == EnemyState.TELEPORT_START) batch.setColor(1f, 1f, 1f, 0.35f);
        else if (hurtTimer > 0) batch.setColor(1f, 0.3f, 0.3f, 1f);
        else batch.setColor(Color.WHITE);

        boolean flipX    = (facing == Direction.LEFT);
        boolean wasFlipped = frame.isFlipX();
        if (flipX != wasFlipped) frame.flip(true, false);


        float alturaDibujo = isBoss ? (type == EnemyType.TOJI ? Constants.TOJI_HEIGHT : Constants.SUKUNA_HEIGHT)
                : Constants.ENEMY_HEIGHT;

        AnimationManager.getInstance().draw(batch, animKey, entityId,
                position.x, position.y,
                alturaDibujo,
                (facing == Direction.LEFT));

        if (flipX != wasFlipped) frame.flip(true, false);
        batch.setColor(Color.WHITE);
    }

    private String resolveAnimKey() {
        if (activationTimer > 0){
            switch (type) {
                case TOJI: return "toji_idle";
                case SUKUNA: return "sukuna_idle";
                default: return "spirit_idle";
            }
        }
        switch (type) {
            case TOJI:
                switch (state) {
                    case TELEPORT_START: return "toji_teleport";
                    case STAB:          return "toji_attack";
                    case CHASE:         return "toji_walk";
                    case PATROL:        return "toji_walk";
                    default:            return "toji_idle";
                }
            case SUKUNA:
                switch (state) {
                    case SLASH_WINDUP:
                    case SLASH_ACTIVE:  return "sukuna_attack";
                    case CHASE:         return "sukuna_walk";
                    case PATROL:        return "sukuna_walk";
                    default:            return "sukuna_idle";
                }
            default:
                if (state == EnemyState.SPIRIT_BOMB) {
                    return "spirit_attack";
                }
                return (state == EnemyState.CHASE || state == EnemyState.PATROL) ? "spirit_walk" : "spirit_idle";
        }
    }
    public void attack(Player player, float difficultyMul) {
        if (state == EnemyState.SPIRIT_BOMB) {
            float damage = getMeleeDamage() * difficultyMul;
            player.takeDamage(damage);
            return;
        }
        if (canAttackMelee()) {
            float damage = getMeleeDamage() * difficultyMul;
            player.takeDamage(damage);
        }
    }
    private void resetTimerIfAnimChanged(String animKey) {
        if (!animKey.equals(lastAnimKey)) {
            AnimationManager.getInstance().resetTimer(entityId);
            lastAnimKey = animKey;
        }
    }

    public void renderProjectiles(ShapeRenderer shape) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        if (state == EnemyState.SLASH_WINDUP) {
            shape.setColor(new Color(1f, 0f, 0f, 0.2f));
            shape.rect(slashHitbox.x, slashHitbox.y, slashHitbox.width, slashHitbox.height);

        } else if (state == EnemyState.SLASH_ACTIVE) {
            shape.setColor(new Color(1f, 0f, 0f, 0.8f));
            shape.rect(slashHitbox.x, slashHitbox.y, slashHitbox.width, slashHitbox.height);
        }

        Gdx.gl.glDisable(GL20.GL_BLEND);
    }


}


