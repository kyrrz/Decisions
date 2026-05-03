package com.svalero.decisions.domain;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.svalero.decisions.manager.AnimationManager;
import com.svalero.decisions.manager.AudioManager;
import com.svalero.decisions.manager.LevelManager;
import com.svalero.decisions.manager.ResourceManager;
import com.svalero.decisions.util.Constants;
import com.svalero.decisions.util.Decisions;
import com.svalero.decisions.util.Decisions.AttackType;
import com.svalero.decisions.util.Decisions.Direction;
import com.svalero.decisions.util.Decisions.PlayerState;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

import static com.svalero.decisions.util.Constants.DOMAIN_DURATION;

@Getter
@Setter
public class Player extends Character {

    private static final String ENTITY_ID = "gojo";
    private String lastAnimKey = "";
    private int     lives;
    private float   cursedEnergy;
    private boolean domainReady;
    private float   ceMultiplier  = 1f;
    private float   ceBuffTimer   = 0f;
    private float startWaitTimer = 5f;
    private float redCooldown;
    private float blueCooldown;
    private float purpleCooldown;
    private PlayerState playerState;
    private float       hurtTimer;
    private float       invincibleTimer;
    private AttackType  lastAttack;
    private float   domainTimer;
    private boolean domainActive;
    private boolean isDropping = false;
    public static class PlayerProjectile {
        public com.badlogic.gdx.math.Vector2   pos;
        public com.badlogic.gdx.math.Vector2   vel;
        public com.badlogic.gdx.math.Rectangle bounds;
        public boolean   active;
        public float     damage;
        public AttackType type;
        public float      radius;
        public List<Character> hitTargets = new ArrayList<>();

        public PlayerProjectile(float x, float y, float dirX, AttackType type) {
            this.type   = type;
            this.active = true;
            this.damage = damageFor(type);
            this.radius = radiusFor(type);
            float speed = type == AttackType.PURPLE ? 380f : 310f;
            this.pos    = new com.badlogic.gdx.math.Vector2(x, y);
            this.vel    = new com.badlogic.gdx.math.Vector2(dirX * speed, 0f);
            this.bounds = new com.badlogic.gdx.math.Rectangle(x - radius, y - radius, radius * 2, radius * 2);

        }

        private static float damageFor(AttackType t) {
            switch (t) { case RED: return Constants.RED_DAMAGE; case BLUE: return Constants.BLUE_DAMAGE; default: return Constants.PURPLE_DAMAGE; }
        }
        private static float radiusFor(AttackType t) {
            switch (t) { case RED: return 10f; case BLUE: return 12f; default: return 50f; }
        }

        public void update(float delta) {
            pos.x += vel.x * delta;
            pos.y += vel.y * delta;
            bounds.setPosition(pos.x - radius, pos.y - radius);
            if (pos.x < -200 || pos.x > Constants.SCREEN_WIDTH + 200) active = false;
        }
    }

    private final List<PlayerProjectile> projectiles = new ArrayList<>();

    public Player(float x, float y) {
        super(x, y, Constants.PLAYER_WIDTH, Constants.PLAYER_HEIGHT, Constants.PLAYER_MAX_HP);
        this.lives        = Constants.PLAYER_MAX_LIVES;
        this.cursedEnergy = 0f;
        this.playerState  = PlayerState.IDLE;
    }

    @Override
    public void update(float delta) {
        if (!alive) return;
        if (startWaitTimer > 0) startWaitTimer -= delta;
        if (hurtTimer       > 0) hurtTimer       -= delta;
        if (invincibleTimer > 0) invincibleTimer  -= delta;
        if (redCooldown     > 0) redCooldown      -= delta;
        if (blueCooldown    > 0) blueCooldown     -= delta;
        if (purpleCooldown  > 0) purpleCooldown   -= delta;
        if (ceBuffTimer     > 0) { ceBuffTimer    -= delta; } else { ceMultiplier = 1f; }
        if (domainTimer     > 0) { domainTimer    -= delta; domainActive = true; }
        else                     { domainActive   = false; }

        handleInput(delta);
        applyGravity(delta);


        AnimationManager.getInstance().update(ENTITY_ID, delta);

        for (PlayerProjectile p : projectiles) p.update(delta);
        projectiles.removeIf(p -> !p.active);

        position.x = Math.max(0, Math.min(position.x, Constants.SCREEN_WIDTH - bounds.width));
        syncBounds();

        domainReady = cursedEnergy >= Constants.CE_NEEDED_FOR_DOMAIN;
    }

    private void handleInput(float delta) {
        boolean moving = false;
        if (startWaitTimer > 0 ) return;
        if (Gdx.input.isKeyPressed(Keys.LEFT)  || Gdx.input.isKeyPressed(Keys.A)) {
            position.x -= Constants.PLAYER_SPEED * delta; facing = Direction.LEFT; moving = true;
        }
        if (Gdx.input.isKeyPressed(Keys.RIGHT) || Gdx.input.isKeyPressed(Keys.D)) {
            position.x += Constants.PLAYER_SPEED * delta; facing = Direction.RIGHT; moving = true;
        }
        if ((Gdx.input.isKeyJustPressed(Keys.SPACE) || Gdx.input.isKeyJustPressed(Keys.UP)
                || Gdx.input.isKeyJustPressed(Keys.W)) && onGround) {
            velocity.y = Constants.PLAYER_JUMP; onGround = false;
        }
        if (Gdx.input.isKeyPressed(Keys.S) || Gdx.input.isKeyJustPressed(Keys.DOWN)) {
            isDropping = true;
        } else {
            isDropping = false;
        }

        if (Gdx.input.isKeyJustPressed(Keys.Q) && redCooldown    <= 0f) {
            AudioManager.getInstance().playSound("red");
            fireAttack(AttackType.RED);
            redCooldown    = Constants.RED_COOLDOWN;
        }
        if (Gdx.input.isKeyJustPressed(Keys.E) && blueCooldown   <= 0f) {
            AudioManager.getInstance().playSound("blue");
            fireAttack(AttackType.BLUE);
            blueCooldown   = Constants.BLUE_COOLDOWN;
        }
        if (Gdx.input.isKeyJustPressed(Keys.X) && purpleCooldown <= 0f) {
            AudioManager.getInstance().playSound("purple");
            fireAttack(AttackType.PURPLE);
            purpleCooldown = Constants.PURPLE_COOLDOWN;
        }
        if (Gdx.input.isKeyJustPressed(Keys.Z) && domainReady && !domainActive) {
            AudioManager.getInstance().playSound("domain");
            activateDomain();
        }
        if      (playerState == PlayerState.ATTACKING && lastAttack != null);
        else if (!onGround)  playerState = PlayerState.JUMPING;
        else if (moving)     playerState = PlayerState.RUNNING;
        else                 playerState = PlayerState.IDLE;
    }

    private void fireAttack(AttackType type) {
        float cx   = position.x + bounds.width / 2f;
        float cy   = position.y + bounds.height * 0.55f;
        float dirX = facing == Direction.RIGHT ? 1f : -1f;
        projectiles.add(new PlayerProjectile(cx, cy, dirX, type));
        lastAttack  = type;
        playerState = PlayerState.ATTACKING;
        AnimationManager.getInstance().resetTimer(ENTITY_ID);
    }

    public void activateDomain() {
        domainActive = true;
        domainTimer  = DOMAIN_DURATION;
        cursedEnergy = 0f;
        domainReady  = false;
        playerState  = PlayerState.ATTACKING;
        lastAttack   = null;
        AnimationManager.getInstance().resetTimer(ENTITY_ID);
    }

    @Override
    public void takeDamage(float amount) {
        if (invincibleTimer > 0) return;
        super.takeDamage(amount);
        hurtTimer       = 0.3f;
        invincibleTimer = 1.0f;
        playerState     = PlayerState.HURT;
    }

    @Override
    protected void onDeath() {
        lives--;
        if (lives > 0) revive();
    }

    private void revive() {
        hp = maxHp * 0.5f; alive = true; velocity.set(0, 0);
        position.y = Constants.GROUND_Y; invincibleTimer = 2.0f;
    }

    public void collectItem(Item item) {
        if (item.getType() == Item.ItemType.CURSED_ENERGY) {
            cursedEnergy = Math.min(cursedEnergy + item.getValue() * ceMultiplier, Constants.CE_NEEDED_FOR_DOMAIN);
        } else if (item.getType() == Item.ItemType.LIFE) {
            hp = Math.min(hp + 30f, maxHp);
        }
        item.collect();
    }

    public void setCeMultiplier(float multiplier, float duration) {
        ceMultiplier = multiplier; ceBuffTimer = duration;
    }

    @Override
    public void render(SpriteBatch batch) {
        if (!alive) return;

        if (invincibleTimer > 0 && (int)(invincibleTimer * 12) % 2 == 0) return;

        String animKey = resolveAnimKey();
        resetTimerIfAnimChanged(animKey);

        AnimationManager am = AnimationManager.getInstance();
        TextureRegion frame = am.getFrame(animKey, ENTITY_ID);

        if (playerState == PlayerState.ATTACKING && am.isAnimationFinished(animKey, ENTITY_ID)) {
            playerState = PlayerState.IDLE;
            lastAttack  = null;
        }

        if (frame == null) return;

        if      (hurtTimer > 0)    batch.setColor(1f, 0.3f, 0.3f, 1f);
        else if (domainActive)     batch.setColor(0.8f, 0.5f, 1f, 1f);
        else if (ceBuffTimer > 0)  batch.setColor(0.5f, 1f, 1f, 1f);
        else                       batch.setColor(Color.WHITE);

        boolean flipX = (facing == Direction.LEFT);
        boolean wasFlipped = frame.isFlipX();
        if (flipX != wasFlipped) frame.flip(true, false);

        AnimationManager.getInstance().draw(batch, animKey, ENTITY_ID,
                position.x, position.y, Constants.PLAYER_HEIGHT, (facing == Direction.LEFT));

        if (flipX != wasFlipped) frame.flip(true, false);
        batch.setColor(Color.WHITE);
    }

    private String resolveAnimKey() {
        if (domainActive)                           return "gojo_domain";
        if (playerState == PlayerState.ATTACKING && lastAttack != null) {
            switch (lastAttack) {
                case RED:    return "gojo_red";
                case BLUE:   return "gojo_blue";
                case PURPLE: return "gojo_purple";
            }
        }
        switch (playerState) {
            case JUMPING: return "gojo_jump";
            case RUNNING: return "gojo_walk";
            case HURT:    return "gojo_idle";
            default:      return "gojo_idle";
        }
    }

    private void resetTimerIfAnimChanged(String animKey) {
        if (!animKey.equals(lastAnimKey)) {
            AnimationManager.getInstance().resetTimer(ENTITY_ID);
            lastAnimKey = animKey;
        }
    }

    public void renderProjectiles(ShapeRenderer shape) {
        for (PlayerProjectile p : projectiles) {
            if (!p.active) continue;
            switch (p.type) {
                case RED:    shape.setColor(new Color(1f, 0.15f, 0.15f, 1f)); break;
                case BLUE:   shape.setColor(new Color(0.15f, 0.35f, 1f, 1f)); break;
                case PURPLE: shape.setColor(new Color(0.75f, 0f, 1f, 1f));   break;
            }
            shape.circle(p.pos.x, p.pos.y, p.radius);
            shape.setColor(new Color(1f, 1f, 1f, 0.4f));
            shape.circle(p.pos.x, p.pos.y, p.radius * 0.4f);
        }
    }


}
