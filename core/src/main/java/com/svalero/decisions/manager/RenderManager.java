package com.svalero.decisions.manager;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;
import com.svalero.decisions.domain.Enemy;
import com.svalero.decisions.domain.Item;
import com.svalero.decisions.domain.Player;
import com.svalero.decisions.util.Constants;
import com.svalero.decisions.util.Decisions.GameState;

import java.util.List;

public class RenderManager {

    private static RenderManager instance;
    private SpriteBatch batch;
    private ShapeRenderer shape;
    private OrthographicCamera camera;

    private RenderManager() {}

    public static RenderManager getInstance() {
        if (instance == null) instance = new RenderManager();
        return instance;
    }

    public void init() {
        batch = new SpriteBatch();
        shape = new ShapeRenderer();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);
    }

    public void render(Player player, LevelManager levelMgr, GameState state, float stateTimer) {
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        shape.setProjectionMatrix(camera.combined);

        Gdx.gl.glClearColor(0.02f, 0f, 0.08f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);


        if (state == GameState.DOMAIN_EXPANSION || player.isDomainActive()) renderDomainBackground();
        else renderBackground();


        shape.begin(ShapeType.Filled);
        renderPlatforms(levelMgr.getPlatforms());
        renderGround();
        shape.end();


        batch.begin();
        if (levelMgr.getYuta() != null) levelMgr.getYuta().renderSprite(batch);
        player.render(batch);
        for (Enemy e : levelMgr.getEnemies()) e.render(batch);
        if (levelMgr.getBoss() != null) levelMgr.getBoss().render(batch);
        batch.end();


        shape.begin(ShapeType.Filled);
        player.renderProjectiles(shape);
        for (Enemy e : levelMgr.getEnemies()) {
            e.renderProjectiles(shape);
            for (Item orb : e.getDroppedItems()) if (!orb.isCollected()) orb.render(shape);
        }
        if (levelMgr.getBoss() != null) levelMgr.getBoss().renderProjectiles(shape);
        for (Item item : levelMgr.getLifeItems()) if (!item.isCollected()) item.render(shape);
        shape.end();


        renderEnemyBars(levelMgr);
        if (levelMgr.getBoss() != null && levelMgr.getBoss().isAlive()) {
            renderBossHealthBar(levelMgr.getBoss());
        }


        renderHUD(player, levelMgr);
        renderNPCInteraction(player, levelMgr);

        if (state == GameState.GAME_OVER) renderOverlay("GAME OVER", Color.RED);
        if (state == GameState.VICTORY) renderOverlay("VICTORY!", new Color(0.7f, 0f, 1f, 1f));
        if (state == GameState.DOMAIN_EXPANSION) renderDomainText(stateTimer);
    }

    private void renderHUD(Player player, LevelManager levelMgr) {
        float pad = Constants.UI_PADDING;
        float barW = Constants.BAR_WIDTH;
        float barH = Constants.BAR_HEIGHT;

        shape.begin(ShapeType.Filled);
        shape.setColor(Color.DARK_GRAY);
        shape.rect(pad, Constants.SCREEN_HEIGHT - pad - barH, barW, barH);
        shape.setColor(new Color(0.2f, 0.9f, 0.3f, 1f));
        shape.rect(pad, Constants.SCREEN_HEIGHT - pad - barH, barW * (player.getHp() / player.getMaxHp()), barH);

        float ceY = Constants.SCREEN_HEIGHT - pad - barH * 2 - 6;
        shape.setColor(Color.DARK_GRAY);
        shape.rect(pad, ceY, barW, barH);
        float ceRatio = player.getCursedEnergy() / Constants.CE_NEEDED_FOR_DOMAIN;
        Color ceColor = new Color(0.5f, 0f, 0.8f, 1f);
        if (player.getCeMultiplier() > 1.0f){
            ceColor = new Color(0.7f, 0.3f, 1f, 1f);
        }
        if (player.isDomainReady()){
            ceColor = new Color(1f, 1f, 1f, 1f);
        }
        shape.setColor(ceColor);
        shape.rect(pad, ceY, barW * ceRatio, barH);


        renderCooldownPips(player);
        shape.end();

        batch.begin();
        ResourceManager rm = ResourceManager.getInstance();
        rm.getUiFont().draw(batch, "HP", pad, Constants.SCREEN_HEIGHT - 2f);
        rm.getUiFont().draw(batch, "CE " + (int)player.getCursedEnergy(), pad, Constants.SCREEN_HEIGHT - barH - 8f);
        rm.getUiFont().draw(batch, "Lives: " + player.getLives(), Constants.SCREEN_WIDTH - 110f, Constants.SCREEN_HEIGHT - 2f);
        if (player.isDomainReady()) rm.getTitleFont().draw(batch, "[E] DOMAIN!", pad, ceY - 10f);
        if (player.getCeMultiplier() > 1.0f) {
            batch.begin();
            rm.getUiFont().setColor(Color.CYAN);
            rm.getUiFont().draw(batch, "BUFF: x1.5 CE", pad, ceY - 15);
            batch.end();
        }
        if (levelMgr.getYuta() != null && levelMgr.getYuta().isDialogOpen()) {
            batch.begin();
            rm.getUiFont().draw(batch, levelMgr.getYuta().getDialogueText(),
                    levelMgr.getYuta().getPosition().x,
                    levelMgr.getYuta().getPosition().y + 100);
            batch.end();
        }
        batch.end();
    }

    private void renderCooldownPips(Player player) {
        float baseX = Constants.UI_PADDING;
        float baseY = 20f;
        float w = 55f, h = 12f, gap = 65f;

        drawCooldownBar(baseX, baseY, w, h, player.getRedCooldown(), Constants.RED_COOLDOWN, Color.RED, "Z");
        drawCooldownBar(baseX + gap, baseY, w, h, player.getBlueCooldown(), Constants.BLUE_COOLDOWN, Color.BLUE, "X");
        drawCooldownBar(baseX + gap * 2, baseY, w, h, player.getPurpleCooldown(), Constants.PURPLE_COOLDOWN, Color.PURPLE, "C");
    }

    private void drawCooldownBar(float x, float y, float w, float h, float cd, float max, Color col, String label) {
        shape.setColor(Color.BLACK);
        shape.rect(x, y, w, h);
        float ratio = 1f - (cd / max);
        shape.setColor(cd <= 0 ? col : col.cpy().mul(0.3f, 0.3f, 0.3f, 1f));
        shape.rect(x, y, w * Math.max(0, ratio), h);
    }

    // Métodos de apoyo (Background, Ground, etc.)
    private void renderBackground() {
        shape.begin(ShapeType.Filled);
        shape.setColor(new Color(0.02f, 0f, 0.08f, 1f));
        shape.rect(0, 0, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);
        shape.end();
    }
    private void renderDomainBackground() {
        Texture background = ResourceManager.getInstance().getTexture("domain");
        batch.begin();
        batch.draw(background, 0, 0, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);
        batch.end();
    }
    private void renderPlatforms(List<Rectangle> platforms) {
        shape.setColor(new Color(0.25f, 0.1f, 0.4f, 1f));
        for (Rectangle p : platforms) shape.rect(p.x, p.y, p.width, p.height);
    }
    private void renderGround() {
        shape.setColor(new Color(0.15f, 0.05f, 0.25f, 1f));
        shape.rect(0, 0, Constants.SCREEN_WIDTH, Constants.GROUND_Y);
    }
    private void renderEnemyBars(LevelManager levelMgr) {
        shape.begin(ShapeType.Filled);
        for (Enemy e : levelMgr.getEnemies()) {
            if (!e.isAlive()) continue;
            shape.setColor(Color.RED);
            shape.rect(e.getPosition().x, e.getPosition().y + e.getBounds().height + 5, e.getBounds().width * (e.getHp() / e.getMaxHp()), 4);
        }
        shape.end();
    }
    private void renderBossHealthBar(Enemy boss) {
        shape.begin(ShapeType.Filled);
        float width = 400f;
        float height = 20f;
        float x = (Constants.SCREEN_WIDTH - width) / 2f;
        float y = Constants.SCREEN_HEIGHT - 50f;

        shape.setColor(Color.BLACK);
        shape.rect(x, y, width, height);
        shape.setColor(Color.RED);
        shape.rect(x, y, width * (boss.getHp() / boss.getMaxHp()), height);
        shape.end();

        batch.begin();
        ResourceManager.getInstance().getUiFont().draw(batch, boss.getType().toString(), x, y + height + 15f);
        batch.end();
    }

    private void renderNPCInteraction(Player player, LevelManager levelMgr) {
        if (levelMgr.getYuta() != null && levelMgr.getYuta().getInteractZone().overlaps(player.getBounds())) {
            if (!levelMgr.getYuta().isBuffGiven()) {
                batch.begin();
                ResourceManager.getInstance().getUiFont().draw(batch, "PULSA [F] PARA HABLAR CON YUTA",
                        Constants.SCREEN_WIDTH / 2f - 100f, 100f);
                batch.end();
            }
        }
    }
    private void renderOverlay(String text, Color color) {

        Gdx.gl.glEnable(GL20.GL_BLEND);
        shape.begin(ShapeType.Filled);
        shape.setColor(0, 0, 0, 0.7f);
        shape.rect(0, 0, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);
        shape.end();

        batch.begin();
        ResourceManager.getInstance().getTitleFont().setColor(color);
        ResourceManager.getInstance().getTitleFont().draw(batch, text, Constants.SCREEN_WIDTH/2f - 100, Constants.SCREEN_HEIGHT/2f + 50);

        ResourceManager.getInstance().getUiFont().setColor(Color.WHITE);
        ResourceManager.getInstance().getUiFont().draw(batch, "PULSA [R] PARA REINTENTAR", Constants.SCREEN_WIDTH/2f - 120, Constants.SCREEN_HEIGHT/2f - 20);
        batch.end();
    }
    private void renderDomainText(float timer) {
        batch.begin();
        ResourceManager.getInstance().getTitleFont().draw(batch, "INFINITE VOID", Constants.SCREEN_WIDTH/2f - 150, Constants.SCREEN_HEIGHT/2f + 100);
        batch.end();
    }
    public void dispose() {
        if (batch != null) batch.dispose();
        if (shape != null) shape.dispose();
    }
}
