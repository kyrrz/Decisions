package com.svalero.decisions.domain;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.svalero.decisions.manager.AudioManager;
import com.svalero.decisions.manager.ResourceManager;
import com.svalero.decisions.util.Constants;
import com.svalero.decisions.util.Decisions.AttackType;
import com.svalero.decisions.util.Decisions.Direction;
import com.svalero.decisions.util.Decisions.PlayerState;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Player extends Character {

    private int lives;
    private float cursedEnergy;
    private boolean domainReady;
    private float ceMultiplier = 1f;
    private float ceBuffTimer = 0f;
    private float redCooldown;
    private float blueCooldown;
    private float purpleCooldown;
    private PlayerState playerState;
    private float hurtTimer;
    private float invincibilityTimer;
    private List<PlayerProjectile> projectiles;
    private float domainTimer;
    private boolean domainActive;
    public static final float DOMAIN_DURATION = 3.0f;
    public static final float INVINCIBILITY_DURATION = 0.5f;
    private float stateTime = 0f;

    public void restoreFullCE() {
        setCursedEnergy(100f);
    }


    public static class PlayerProjectile {
        public Vector2 pos;
        public Vector2 vel;
        public Rectangle bounds;
        public boolean active;
        public float damage;
        public AttackType type;
        public float radius;

        public PlayerProjectile(float x, float y, float dirX, AttackType type) {
            this.type = type;
            this.active = true;
            this.damage = getDamage(type);
            this.radius = getRadius(type);
            float speed = type == AttackType.PURPLE ? 380f : 300f;
            this.pos = new Vector2(x, y);
            this.vel = new Vector2(dirX * speed, type == AttackType.BLUE ? 40f : 0f);
            float w = radius * 2;
            this.bounds = new Rectangle(x - radius, y - radius, w, w);
        }

        private static float getDamage(AttackType t) {
            switch (t) {
                case RED: return Constants.RED_DAMAGE;
                case BLUE: return Constants.BLUE_DAMAGE;
                case PURPLE: return Constants.PURPLE_DAMAGE;
                default: return 10f;
            }
        }

        private static float getRadius(AttackType t) {
            switch (t) {
                case RED: return 10f;
                case BLUE: return 12f;
                case PURPLE: return 40f;
                default: return 10f;
            }
        }

        public void update(float delta) {
            pos.x += vel.x * delta;
            pos.y += vel.y * delta;
            bounds.setPosition(pos.x - radius, pos.y - radius);
            if (pos.x < -200 || pos.x > Constants.SCREEN_WIDTH + 200) active = false;
        }
    }

    public Player(float x, float y) {
        super(x, y, Constants.PLAYER_WIDTH, Constants.PLAYER_HEIGHT, Constants.PLAYER_MAX_HP);
        this.lives = Constants.PLAYER_MAX_LIVES;
        this.cursedEnergy = 0f;
        this.domainReady = false;
        this.playerState = PlayerState.IDLE;
        this.projectiles = new ArrayList<>();
    }

    @Override
    public void update(float delta) {
        stateTime += delta;
        if (!alive) return;

        if (hurtTimer > 0) hurtTimer -= delta;
        if (invincibilityTimer > 0) invincibilityTimer -= delta;
        if (redCooldown > 0) redCooldown -= delta;
        if (blueCooldown > 0) blueCooldown -= delta;
        if (purpleCooldown > 0) purpleCooldown -= delta;

        if (domainTimer > 0) {
            domainTimer -= delta;
            domainActive = true;
        } else {
            domainActive = false;
        }

        if (ceBuffTimer > 0) {
            ceBuffTimer -= delta;
        } else {
            ceMultiplier = 1f;
        }

        handleInput(delta);
        applyGravity(delta);

        for (PlayerProjectile p : projectiles) p.update(delta);
        projectiles.removeIf(p -> !p.active);

        position.x = Math.max(0, Math.min(position.x, Constants.SCREEN_WIDTH - bounds.width));
        syncBounds();
        domainReady = cursedEnergy >= Constants.CE_NEEDED_FOR_DOMAIN;
    }

    private void handleInput(float delta) {
        boolean moving = false;
        if (Gdx.input.isKeyPressed(Keys.LEFT) || Gdx.input.isKeyPressed(Keys.A)) {
            position.x -= Constants.PLAYER_SPEED * delta;
            facing = Direction.LEFT;
            moving = true;
        }
        if (Gdx.input.isKeyPressed(Keys.RIGHT) || Gdx.input.isKeyPressed(Keys.D)) {
            position.x += Constants.PLAYER_SPEED * delta;
            facing = Direction.RIGHT;
            moving = true;
        }
        if ((Gdx.input.isKeyJustPressed(Keys.UP) || Gdx.input.isKeyJustPressed(Keys.W) || Gdx.input.isKeyJustPressed(Keys.SPACE)) && onGround) {
            velocity.y = Constants.PLAYER_JUMP;
            onGround = false;
        }

        if (Gdx.input.isKeyJustPressed(Keys.Q) && redCooldown <= 0f) {
            AudioManager.getInstance().playSound("red");
            fireAttack(AttackType.RED);
            redCooldown = Constants.RED_COOLDOWN;
        }
        if (Gdx.input.isKeyJustPressed(Keys.E) && blueCooldown <= 0f) {
            AudioManager.getInstance().playSound("blue");
            fireAttack(AttackType.BLUE);
            blueCooldown = Constants.BLUE_COOLDOWN;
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
        playerState = !onGround ? PlayerState.JUMPING : (moving ? PlayerState.RUNNING : PlayerState.IDLE);
    }

    private void fireAttack(AttackType type) {
        float cx = position.x + bounds.width / 2;
        float cy = position.y + bounds.height * 0.6f;
        float dirX = facing == Direction.RIGHT ? 1f : -1f;
        projectiles.add(new PlayerProjectile(cx, cy, dirX, type));
    }

    public void activateDomain() {
        domainActive = true;
        domainTimer = DOMAIN_DURATION;
        cursedEnergy = 0f;
        domainReady = false;
    }

    @Override
    public void render(SpriteBatch batch) {
        if (!alive) return;
        if (invincibilityTimer > 0 && (int)(invincibilityTimer * 10) % 2 == 0) return;

        TextureRegion region = ResourceManager.getInstance().getRegion(ResourceManager.SPR_GOJO);
        if (region != null) {
            float bob = 0;
            float rotation = 0;
            if (Math.abs(velocity.x) > 0.1f) {
                rotation = (float) Math.sin(stateTime * 10f) * 5f;
            } else {
                bob = (float) Math.sin(stateTime * 3f) * 6f;
            }
            float x = position.x;
            float w = bounds.width;
            if (facing == Direction.LEFT && !region.isFlipX()) region.flip(true, false);
            if (facing == Direction.RIGHT && region.isFlipX()) region.flip(true, false);

            batch.draw(region,
                    position.x, position.y + bob,
                    bounds.width / 2f, bounds.height / 2f,
                    bounds.width, bounds.height,
                    1f, 1f,
                    rotation);
        }
        }


    public void renderProjectiles(ShapeRenderer shape) {
        for (PlayerProjectile p : projectiles) {
            if (!p.active) continue;
            shape.setColor(p.type == AttackType.RED ? Color.RED : (p.type == AttackType.BLUE ? Color.BLUE : Color.PURPLE));
            shape.circle(p.pos.x, p.pos.y, p.radius);
        }
    }

    public void collectItem(Item item) {
        if (item.getType() == Item.ItemType.CURSED_ENERGY) {
            cursedEnergy = Math.min(cursedEnergy + item.getValue() * ceMultiplier, Constants.CE_NEEDED_FOR_DOMAIN);

        } else if (item.getType() == Item.ItemType.LIFE) {
            hp = Math.min(hp + 30f, maxHp);
        }
        item.collect();
    }
    @Override
    public void takeDamage(float amount) {
        if (invincibilityTimer > 0) return;

        super.takeDamage(amount);
        invincibilityTimer = INVINCIBILITY_DURATION;

    }
    @Override
    protected void onDeath() {
        lives--;
        if (lives > 0) revive();
    }

    private void revive() {
        hp = maxHp * 0.5f;
        alive = true;
        position.y = Constants.GROUND_Y;
        invincibilityTimer = 2.0f;
    }

    public void setCeMultiplier(float mult, float dur) {
        this.ceMultiplier = mult;
        this.ceBuffTimer = dur;
    }


}
