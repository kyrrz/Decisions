package com.svalero.decisions.manager;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.utils.Disposable;
import com.svalero.decisions.util.Constants;
import lombok.Builder;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;
@Data


public class ResourceManager implements Disposable {

    private static ResourceManager instance;

    private final Map<String, Texture>    textures = new HashMap<>();
    private final Map<String, TextureRegion> regions = new HashMap<>();
    private BitmapFont titleFont;
    private BitmapFont uiFont;
    private BitmapFont smallFont;

    public static final String SPR_GOJO = "gojo";
    public static final String SPR_TOJI = "toji";
    public static final String SPR_SUKUNA = "sukuna";
    public static final String SPR_YUTA = "yuta";
    public static final String SPR_DOMAIN = "domain";
    public static final String SPR_GETO = "geto";
    public static final String SPR_YUJI = "yuji";
    public static final String SPR_SPIRIT = "spirit";
    public static final String SPR_DOMAIN_EXPANSION = "gojo_domain";
    private ResourceManager() {}

    public static ResourceManager getInstance() {
        if (instance == null) instance = new ResourceManager();
        return instance;
    }

    public void loadAll() {
        createFonts();
        createProceduralTextures();
        loadSprites();
    }

    private void loadSprites() {
        loadSprite(SPR_GOJO, "gojo.png", 48, 82, new Color(0.8f,0.8f, 1f, 1f));
        loadSprite(SPR_SUKUNA, "sukuna.png", 48, 82, new Color(0.8f,0.8f, 1f, 1f));
        loadSprite(SPR_TOJI, "toji.png", 60, 82, new Color(0.8f, 1f, 1f, 1f));
        loadSprite(SPR_YUTA, "yuta.png", 48, 82, new Color(0.8f, 1f, 1f, 1f));
        loadSprite(SPR_DOMAIN, "infinitevoid.jpg", Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT, new Color(0.8f,0.8f, 1f, 1f));
        loadSprite(SPR_GETO, "suguru.png", 48, 82, new Color(0.8f,0.8f, 1f, 1f));
        loadSprite(SPR_YUJI, "yuji.png", 48, 82, new Color(0.8f,1f, 1f, 1f));
        loadSprite(SPR_SPIRIT, "spirit.png", 48, 82, new Color(0.8f,1f, 1f, 1f));
        loadSprite(SPR_DOMAIN_EXPANSION, "gojo_domain.png", 600, 300, Color.WHITE);

    }

    private void loadSprite(String spriteName, String spritePath, int width, int height, Color color) {
        try{
            if (Gdx.files.internal(spritePath).exists()) {
                Texture texture = new Texture(Gdx.files.internal(spritePath));
                texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
                textures.put(spriteName, texture);
                regions.put(spriteName, new TextureRegion(texture));
                return;
            }
        } catch (Exception ignored) {

        }
    }
    private void createProceduralTextures() {
        textures.put("pixel_white",  createSolidTexture(1,   1,   Color.WHITE));
        textures.put("pixel_black",  createSolidTexture(1,   1,   Color.BLACK));
        textures.put("bg_sky",       createGradientTexture(800, 480,
            new Color(0.02f, 0f, 0.08f, 1f),
            new Color(0.08f, 0f, 0.20f, 1f)));
        textures.put("platform",     createSolidTexture(64, 16, new Color(0.2f, 0.1f, 0.3f, 1f)));
        textures.put("ground",       createSolidTexture(800, 16, new Color(0.15f, 0.05f, 0.25f, 1f)));
    }

    private Texture createSolidTexture(int w, int h, Color color) {
        Pixmap pm = new Pixmap(w, h, Pixmap.Format.RGBA8888);
        pm.setColor(color);
        pm.fill();
        Texture t = new Texture(pm);
        pm.dispose();
        return t;
    }

    private Texture createGradientTexture(int w, int h, Color top, Color bottom) {
        Pixmap pm = new Pixmap(w, h, Pixmap.Format.RGBA8888);
        for (int y = 0; y < h; y++) {
            float t = (float) y / h;
            float r = top.r + (bottom.r - top.r) * t;
            float g = top.g + (bottom.g - top.g) * t;
            float b = top.b + (bottom.b - top.b) * t;
            pm.setColor(r, g, b, 1f);
            pm.drawLine(0, y, w - 1, y);
        }
        Texture tex = new Texture(pm);
        pm.dispose();
        return tex;
    }

    private void createFonts() {
        titleFont = new BitmapFont();
        titleFont.getData().setScale(3f);
        titleFont.setColor(new Color(0.8f, 0.3f, 1f, 1f));

        uiFont = new BitmapFont();
        uiFont.getData().setScale(1.4f);
        uiFont.setColor(Color.WHITE);

        smallFont = new BitmapFont();
        smallFont.getData().setScale(1f);
        smallFont.setColor(Color.LIGHT_GRAY);
    }

    public Texture  getTexture(String key) { return textures.get(key); }

    @Override
    public void dispose() {
        for (Texture t : textures.values()) t.dispose();
        textures.clear();
        regions.clear();
        if (titleFont != null) titleFont.dispose();
        if (uiFont    != null) uiFont.dispose();
        if (smallFont != null) smallFont.dispose();
    }

    public TextureRegion getRegion(String key) {
        return regions.get(key);
    }

}
