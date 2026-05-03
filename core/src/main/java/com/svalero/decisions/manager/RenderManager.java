package com.svalero.decisions.manager;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;
import com.svalero.decisions.domain.*;
import com.svalero.decisions.util.Constants;
import com.svalero.decisions.util.Decisions.GameState;
import lombok.Data;

import java.util.List;
@Data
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

    public void render(Player player, LevelManager levelMgr, GameState state, float stateTimer,
                       boolean inTransition, float transitionTimer, float cutInX, float cutInTimer) {
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        shape.setProjectionMatrix(camera.combined);

        Gdx.gl.glClearColor(0.02f, 0f, 0.08f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);


        if (state == GameState.DOMAIN_EXPANSION || player.isDomainActive()) renderDomainBackground();
        else renderBackground(levelMgr.getCurrentLevel());


        shape.begin(ShapeType.Filled);
        renderPlatforms(levelMgr.getPlatforms());
        renderGround(levelMgr.getCurrentLevel());
        renderDecorations(levelMgr);
        shape.end();


        batch.begin();
        if (levelMgr.getCurrentNPC() != null) levelMgr.getCurrentNPC().renderSprite(batch);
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


        renderHUD(player, levelMgr,state, stateTimer, inTransition, transitionTimer);
        renderNPCInteraction(player, levelMgr);
        renderCutIn(cutInX, cutInTimer, levelMgr.getCurrentLevel(), player);
        if (state == GameState.GAME_OVER) renderOverlay("GAME OVER", Color.RED);
        if (state == GameState.VICTORY) renderOverlay("VICTORY!", new Color(0.7f, 0f, 1f, 1f));
        if (state == GameState.DOMAIN_EXPANSION) renderDomainText(stateTimer);
        if (state == GameState.PAUSED) renderPauseOverlay(player);

    }

    private void renderDecorations(LevelManager levelMgr) {

        for (Rectangle r : levelMgr.getDecorations()) {
            if (levelMgr.getCurrentLevel() <= 1) {
                shape.setColor(0.6f, 0.2f, 0.1f, 0.5f);
            } else if (levelMgr.getCurrentLevel() == 2) {
                shape.setColor(0.25f, 0.21f, 0.03f, 0.9f);
            }  else if (levelMgr.getCurrentLevel() == 4) {
                if (r.width == 10) {
                    shape.setColor(Color.GRAY);
                } else {
                    shape.setColor(0.05f, 0.01f, 0.03f, 0.6f);
                }
            } else {
                shape.setColor(0.05f, 0.01f, 0.03f, 0.6f);
            }
            shape.rect(r.x, r.y, r.width, r.height);
        }
    }

    private void renderHUD(Player player, LevelManager levelMgr, GameState state,  float stateTimer, boolean inTransition, float transitionTime) {
        float pad = Constants.UI_PADDING;
        float barW = Constants.BAR_WIDTH;
        float barH = Constants.BAR_HEIGHT;

        shape.begin(ShapeType.Filled);
        shape.setColor(Color.DARK_GRAY);
        shape.rect(pad, Constants.SCREEN_HEIGHT - pad - barH, barW, barH);
        shape.setColor(Color.GREEN);
        shape.rect(pad, Constants.SCREEN_HEIGHT - pad - barH, barW * (player.getHp() / player.getMaxHp()), barH);

        float ceY = Constants.SCREEN_HEIGHT - pad - barH * 2 - 10;
        shape.setColor(Color.DARK_GRAY);
        shape.rect(pad, ceY, barW, barH);
        float ceRatio = Math.min(1f, player.getCursedEnergy() / Constants.CE_NEEDED_FOR_DOMAIN);
        shape.setColor(player.isDomainReady() ? Color.WHITE : new Color(0.5f, 0f, 0.8f, 1f));
        shape.rect(pad, ceY, barW * ceRatio, barH);

        renderAbilitiesUI(player);
        if (levelMgr.getCurrentNPC() != null && levelMgr.getCurrentNPC().isDialogOpen()) {
            float dialogX = levelMgr.getCurrentNPC().getPosition().x - 50;
            float dialogY = levelMgr.getCurrentNPC().getPosition().y + 120;
            float dialogW = 525;
            float dialogH = 60;

            shape.setColor(0, 0, 0, 0.7f);
            shape.rect(dialogX, dialogY, dialogW, dialogH);
            shape.end();


            shape.begin(ShapeType.Line);
            shape.setColor(Color.CYAN);
            shape.rect(dialogX, dialogY, dialogW, dialogH);
            shape.end();
            shape.begin(ShapeType.Filled);
        }
        shape.end();
        batch.begin();

        float size = 60f;
        float gap = 20f;
        float totalWidth = size * 3 + gap * 2;
        float startX = (Constants.SCREEN_WIDTH - totalWidth) / 2f;
        float y = 30f + size / 2f + 5f;

        ResourceManager rm = ResourceManager.getInstance();

        rm.getUiFont().draw(batch, "Q", startX + size/2f + 10, y);
        rm.getUiFont().draw(batch, "E", startX + size + gap + size/2f - 5, y);
        rm.getUiFont().draw(batch, "X", startX + (size + gap)*2 + size/2f - 27, y);

        batch.end();
        batch.begin();

        rm.getUiFont().draw(batch, "Vida", pad, Constants.SCREEN_HEIGHT - 25f);
        rm.getUiFont().draw(batch, "EM " + (int)player.getCursedEnergy(), pad, Constants.SCREEN_HEIGHT - barH - 40f);
        rm.getUiFont().draw(batch, "Vidas: " + player.getLives(), Constants.SCREEN_WIDTH - 110f, Constants.SCREEN_HEIGHT - 20f);

        if (player.isDomainReady()) rm.getTitleFont().draw(batch, "[Z] DOMINIO!", pad, ceY - 30f);

        if (player.getCeMultiplier() > 1.0f) {
            rm.getUiFont().setColor(Color.CYAN);
            rm.getUiFont().draw(batch, "BUFF: x1.5 CE", pad, ceY - 10);
            rm.getUiFont().setColor(Color.WHITE);
        }

        if (levelMgr.getCurrentNPC() != null && levelMgr.getCurrentNPC().isDialogOpen()) {
            String msg = levelMgr.getCurrentNPC().getDialogueText();
            if (msg != null) {
                rm.getUiFont().setColor(Color.WHITE);
                rm.getUiFont().draw(batch, msg,
                        levelMgr.getCurrentNPC().getPosition().x - 30,
                        levelMgr.getCurrentNPC().getPosition().y + 160);
            }
        }
        if (inTransition) {
            rm.getTitleFont().setColor(Color.GOLD);
            rm.getTitleFont().draw(batch, "SIGUIENTE NIVEL EN: " + (int)(transitionTime + 1),
                    Constants.SCREEN_WIDTH / 2f - 250, Constants.SCREEN_HEIGHT / 2f);
            rm.getTitleFont().setColor(Color.WHITE);
        }
        renderTimer(batch);

        batch.end();
    }

    private void renderPauseOverlay(Player player)  {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shape.begin(ShapeType.Filled);
        shape.setColor(0, 0, 0, 0.75f);
        shape.rect(0, 0, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);


        float menuW = 500f;
        float menuH = 400f;
        float menuX = (Constants.SCREEN_WIDTH - menuW) / 2f;
        float menuY = (Constants.SCREEN_HEIGHT - menuH) / 2f;

        shape.setColor(0.1f, 0.1f, 0.2f, 0.9f); // Azul muy oscuro
        shape.rect(menuX, menuY, menuW, menuH);

        shape.end();
        shape.begin(ShapeType.Line);
        shape.setColor(Color.CYAN);
        shape.rect(menuX, menuY, menuW, menuH);
        shape.end();


        batch.begin();
        ResourceManager rm = ResourceManager.getInstance();
        float vol = ConfigurationManager.getInstance().getMasterVolume();

        rm.getTitleFont().setColor(Color.WHITE);
        rm.getTitleFont().draw(batch, "PAUSA", menuX + 180, menuY + menuH - 40);

        rm.getUiFont().setColor(Color.LIGHT_GRAY);
        rm.getUiFont().draw(batch, "FLECHAS ARRIBA/ABAJO: VOLUMEN", menuX + 50, menuY + 280);

        // Barra de volumen visual
        rm.getUiFont().draw(batch, "VOLUMEN: " + (int)(vol * 100) + "%", menuX + 50, menuY + 240);


        rm.getUiFont().setColor(Color.WHITE);
        rm.getUiFont().draw(batch, "[R] REINICIAR NIVEL", menuX + 50, menuY + 180);
        rm.getUiFont().draw(batch, "[M] VOLVER AL MENÚ", menuX + 50, menuY + 130);
        rm.getUiFont().draw(batch, "[ESC] CONTINUAR", menuX + 50, menuY + 80);
        rm.getUiFont().draw(batch, "[Q] SALIR DEL JUEGO", menuX + 50, menuY + 30);

        batch.end();
    }


    private void renderTimer(SpriteBatch batch) {
        TimerManager tm = TimerManager.getInstance();
        if (!tm.isRunning() && !tm.isFinished()) return;

        String timeStr = tm.getFormatted();
        float textX = Constants.SCREEN_WIDTH / 2f - 55f;
        float textY = Constants.SCREEN_HEIGHT - 5f;

        if (tm.isRunning()) {
            float pulse = 0.5f + 0.5f * (float) Math.sin(tm.getElapsed() * 3f);
            ResourceManager.getInstance().getUiFont().setColor(
                    new Color(1f, pulse, 1f, 1f));
        } else {
            ResourceManager.getInstance().getUiFont().setColor(Color.GOLD);
        }

        ResourceManager.getInstance().getUiFont().draw(batch, "Tiempo: " + timeStr, Constants.SCREEN_WIDTH - 160f, Constants.SCREEN_HEIGHT - 40f);
        ResourceManager.getInstance().getUiFont().setColor(Color.WHITE);
    }
    private void renderAbilitiesUI(Player player) {
        float size = 40f;
        float gap = 20f;

        float totalWidth = size * 3 + gap * 2;
        float startX = (Constants.SCREEN_WIDTH - totalWidth) / 2f;
        float y = 30f;

        drawAbilityBox(startX, y, size, player.getRedCooldown(), Constants.RED_COOLDOWN, Color.RED, "Q");
        drawAbilityBox(startX + size + gap, y, size, player.getBlueCooldown(), Constants.BLUE_COOLDOWN, Color.BLUE, "E");
        drawAbilityBox(startX + (size + gap) * 2, y, size, player.getPurpleCooldown(), Constants.PURPLE_COOLDOWN, Color.PURPLE, "X");
        drawCooldownBar(startX, y, size, 10, player.getRedCooldown(), Constants.RED_COOLDOWN, Color.RED, "Q");
        drawCooldownBar(startX + size + gap, y, size,10, player.getBlueCooldown(), Constants.BLUE_COOLDOWN, Color.BLUE, "E");
        drawCooldownBar(startX + (size + gap) * 2, y, size,10, player.getPurpleCooldown(), Constants.PURPLE_COOLDOWN, Color.PURPLE, "X");
    }

    private void drawAbilityBox(float x, float y, float size, float cd, float maxCd, Color color, String key) {


        shape.setColor(Color.BLACK);
        shape.rect(x, y, size, size);

        float ratio = 1f - (cd / maxCd);
        shape.setColor(cd <= 0 ? color : color.cpy().mul(0.3f, 0.3f, 0.3f, 1f));
        shape.rect(x, y, size * ratio, size);


        shape.rect(x, y, size, size);
    }

    private void drawCooldownBar(float x, float y, float w, float h, float cd, float max, Color col, String label) {
        shape.setColor(Color.BLACK);
        shape.rect(x, y, w, h);
        float ratio = 1f - (cd / max);
        shape.setColor(cd <= 0 ? col : col.cpy().mul(0.3f, 0.3f, 0.3f, 1f));
        shape.rect(x, y, w * Math.max(0, ratio), h);
    }

    private void renderBackground(int level) {
        shape.begin(ShapeRenderer.ShapeType.Filled);
        if (level == 2) {
            shape.rect(0, 0, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT,
                    Color.LIGHT_GRAY, Color.DARK_GRAY,
                    Color.CYAN, Color.CYAN);

        } else if (level == 3) {
            shape.rect(0, 0, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT,
                    Color.BLACK, Color.BLACK,
                    new Color(0.1f, 0f, 0.15f, 1f), new Color(0.1f, 0f, 0.15f, 1f));
        } else {
            shape.rect(0, 0, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT,
                    Color.WHITE, Color.WHITE,
                    Color.CYAN, Color.CYAN);

        }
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
    private void renderGround(int level) {
        Color colorArriba;
        Color colorAbajo;

        switch(level) {
            case 0, 1:
                colorArriba = new Color(0.02f, 0.4f, 0.02f, 1f); // Verde Oscuro
                colorAbajo = new Color(0.2f, 0.9f, 0.2f, 1f);   // Verde Claro
                break;
            case 2:
                colorArriba = new Color(0.2f, 0.15f, 0.05f, 1f);
                colorAbajo = new Color(0.5f, 0.4f, 0.2f, 1f);
                break;
            case 3:
                colorArriba = new Color(0.1f, 0.01f, 0.02f, 1f);
                colorAbajo = new Color(0.3f, 0.05f, 0.1f, 1f);
                break;
            default:
                colorArriba = Color.DARK_GRAY;
                colorAbajo = Color.GRAY;
                break;
        }

        shape.rect(0, 0, Constants.SCREEN_WIDTH, Constants.GROUND_Y,
            colorAbajo, colorAbajo, colorArriba, colorArriba);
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
        float width = 500f;
        float height = 25f;
        float x = (Constants.SCREEN_WIDTH - width) / 2f;
        float y = Constants.SCREEN_HEIGHT - 80f;

        shape.begin(ShapeType.Filled);

        shape.setColor(0, 0, 0, 0.8f);
        shape.rect(x, y, width, height);

        shape.setColor(Color.RED);
        float hpPercent = boss.getHp() / boss.getMaxHp();
        shape.rect(x, y, width * hpPercent, height);
        shape.end();
        shape.begin(ShapeType.Line);
        shape.setColor(Color.WHITE);
        shape.rect(x - 2, y - 2, width + 4, height + 4);

        shape.end();

        batch.begin();
        ResourceManager rm = ResourceManager.getInstance();
        String bossName = boss.getType().toString();

        float textX = Constants.SCREEN_WIDTH / 2f - 60;
        float textY = y + height + 35f;

        rm.getTitleFont().setColor(Color.BLACK);
        rm.getTitleFont().draw(batch, bossName, textX - 2, textY);
        rm.getTitleFont().draw(batch, bossName, textX + 2, textY);
        rm.getTitleFont().draw(batch, bossName, textX, textY - 2);
        rm.getTitleFont().draw(batch, bossName, textX, textY + 2);

        rm.getTitleFont().setColor(Color.GOLD);
        rm.getTitleFont().draw(batch, bossName, textX, textY);

        batch.end();
    }
    private void renderNPCInteraction(Player player, LevelManager levelMgr) {
        if (levelMgr.getCurrentNPC() != null && levelMgr.getCurrentNPC().getInteractZone().overlaps(player.getBounds())) {
            if (!levelMgr.getCurrentNPC().isBuffGiven()) {
                String name = "ALGUIEN";
                if (levelMgr.getCurrentNPC() instanceof NPCGeto) name = "GETO";
                if (levelMgr.getCurrentNPC() instanceof NPCYuta) name = "YUTA";
                if (levelMgr.getCurrentNPC() instanceof NPCYuji) name = "YUJI";

                batch.begin();
                ResourceManager.getInstance().getUiFont().draw(batch, "PULSA [F] PARA HABLAR CON " + name,
                         levelMgr.getCurrentNPC().getPosition().x / 2f - 25f, levelMgr.getCurrentNPC().getPosition().y  - 20f);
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
        ResourceManager.getInstance().getTitleFont().draw(batch, "INFINITE VOID", Constants.SCREEN_WIDTH - 150, Constants.SCREEN_HEIGHT/2f + 100);
        batch.end();
    }
    private void renderCutIn(float cutInX, float cutInTimer, int currentLevel, Player player) {
        if (cutInTimer <= 0f) return;

        TextureRegion cutIn;
        String titleText = "";
        if (player.isDomainActive()) {
            cutIn = ResourceManager.getInstance().getRegion(ResourceManager.SPR_DOMAIN_EXPANSION);
            titleText = "INFINITE VOID";
        } else if (currentLevel == 3) {

            cutIn = new TextureRegion(ResourceManager.getInstance().getTexture("cutin_sukuna"));
            titleText = "THE STRONGEST VS THE KING";
        } else {
            cutIn = new TextureRegion(ResourceManager.getInstance().getTexture("cutin_toji"));
            titleText = "GOJO VS TOJI";
        }
        if (cutIn == null) return;

        float imgW = 800f;
        float imgH = 400f;
        float imgY = Constants.SCREEN_HEIGHT / 2f - imgH / 2f;

        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(0f, 0f, 0f, 0.85f);
        shape.rect(0, imgY - 10f, Constants.SCREEN_WIDTH ,imgH + 20f);
        shape.end();

        batch.begin();
        float alpha = cutInTimer < 0.4f ? cutInTimer / 0.4f : 1f;
        batch.setColor(1f, 1f, 1f, alpha);
        batch.draw(cutIn, cutInX + Constants.SCREEN_WIDTH / 5f, imgY, imgW, imgH);



        ResourceManager.getInstance().getTitleFont().setColor(new Color(1f, 1f, 1f, alpha));
        ResourceManager.getInstance().getTitleFont().draw(batch, titleText, Constants.SCREEN_WIDTH / 2.0f -150f  , Constants.SCREEN_HEIGHT/5f);

        batch.setColor(Color.WHITE);
        batch.end();
    }
    public void dispose() {
        if (batch != null) batch.dispose();
        if (shape != null) shape.dispose();
    }
}
