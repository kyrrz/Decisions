package com.svalero.decisions.manager;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class ResourceManager implements Disposable {

    private static ResourceManager instance;

    private final Map<String, Texture>       textures = new HashMap<>();
    private final Map<String, TextureRegion> regions  = new HashMap<>();
    private TextureAtlas atlas;

    private BitmapFont titleFont;
    private BitmapFont uiFont;
    private BitmapFont smallFont;

    public static final String SPR_GOJO          = "gojo";
    public static final String SPR_TOJI          = "toji";
    public static final String SPR_SUKUNA        = "sukuna";
    public static final String SPR_YUTA          = "yuta";
    public static final String SPR_DOMAIN        = "domain";
    public static final String SPR_GETO          = "geto";
    public static final String SPR_YUJI          = "yuji";
    public static final String SPR_SPIRIT        = "spirit";
    public static final String SPR_DOMAIN_EXPANSION = "gojo_domain";


    // Sukuna: #009900  Toji: #1C3C7C  Geto: #2063B1  Gojo: #494B74
    private static final int COL_SUKUNA_BG = 0x009900FF;
    private static final int COL_TOJI_BG   = 0x1C3C7CFF;
    private static final int COL_GETO_BG   = 0x2063B1FF;
    private static final int COL_GOJO_BG   = 0x494B74FF;

    private ResourceManager() {}

    public static ResourceManager getInstance() {
        if (instance == null) instance = new ResourceManager();
        return instance;
    }

    public void loadAll() {
        createFonts();
        createProceduralTextures();
        loadSprites();
//        loadSpriteSheets();
        atlas = new TextureAtlas(Gdx.files.internal("decisions.atlas"));
        cleanFullAtlas(atlas);
        loadAnimationsFromAtlas();

    }
    @SuppressWarnings("unchecked")
    private void loadAnimationsFromAtlas() {
        AnimationManager am = AnimationManager.getInstance();


        am.register("gojo_idle",    (Array<TextureRegion>) (Array<? extends TextureRegion>) atlas.findRegions("gojo_idle"),   0.18f);
        am.register("gojo_walk",   (Array<TextureRegion>) (Array<? extends TextureRegion>)  atlas.findRegions("gojo_walk"),   0.15f);
        am.register("gojo_jump",    (Array<TextureRegion>) (Array<? extends TextureRegion>) atlas.findRegions("gojo_jump"),   0.2f, Animation.PlayMode.NORMAL);
        am.register("gojo_blue",    (Array<TextureRegion>) (Array<? extends TextureRegion>) atlas.findRegions("gojo_blue"),   0.15f, Animation.PlayMode.NORMAL);
        am.register("gojo_red",     (Array<TextureRegion>) (Array<? extends TextureRegion>) atlas.findRegions("gojo_red"),    0.12f, Animation.PlayMode.NORMAL);
        am.register("gojo_purple",  (Array<TextureRegion>) (Array<? extends TextureRegion>) atlas.findRegions("gojo_purple"), 0.2f, Animation.PlayMode.NORMAL);
        am.register("gojo_domain",  (Array<TextureRegion>) (Array<? extends TextureRegion>) atlas.findRegions("gojo_domain"), 0.15f, Animation.PlayMode.NORMAL);

        am.register("toji_idle",    (Array<TextureRegion>) (Array<? extends TextureRegion>) atlas.findRegions("toji_idle"),   0.18f);
        am.register("toji_walk",   (Array<TextureRegion>) (Array<? extends TextureRegion>)  atlas.findRegions("toji_walk"),   0.15f);
        am.register("toji_attack",   (Array<TextureRegion>) (Array<? extends TextureRegion>)atlas.findRegions("toji_attack"), 0.09f, Animation.PlayMode.NORMAL);

        am.register("sukuna_idle",  (Array<TextureRegion>) (Array<? extends TextureRegion>) atlas.findRegions("sukuna_idle"), 0.23f);
        am.register("sukuna_walk",  (Array<TextureRegion>) (Array<? extends TextureRegion>) atlas.findRegions("sukuna_walk"), 0.2f);
        am.register("sukuna_attack", (Array<TextureRegion>) (Array<? extends TextureRegion>) atlas.findRegions("sukuna_attack"), 0.16f, Animation.PlayMode.NORMAL);

        am.register("spirit_idle",  (Array<TextureRegion>) (Array<? extends TextureRegion>) atlas.findRegions("spirit_idle"), 0.16f);
        am.register("spirit_walk",  (Array<TextureRegion>) (Array<? extends TextureRegion>) atlas.findRegions("spirit_walk"), 0.15f);
        am.register("spirit_attack", (Array<TextureRegion>) (Array<? extends TextureRegion>) atlas.findRegions("spirit_attack"), 0.16f, Animation.PlayMode.NORMAL);
    }
    private void loadSprites() {
        loadSprite(SPR_YUTA,             "yuta.png",           48,  82, new Color(0.8f, 1f, 1f, 1f));
        loadSprite(SPR_DOMAIN,           "infinitevoid.jpg",   800, 480, Color.BLACK);
        loadSprite(SPR_YUJI,             "yuji.png",           48,  82, new Color(0.8f, 1f, 1f, 1f));
        loadSprite(SPR_SPIRIT,           "spirit.png",         48,  82, new Color(0.8f, 1f, 1f, 1f));
        loadSprite(SPR_DOMAIN_EXPANSION, "gojo_domain.jpg",    600, 300, Color.WHITE);
        loadSprite(SPR_GETO, "suguru.png",           480, 300, Color.WHITE);
    }

    private void loadSprite(String key, String path, int fw, int fh, Color fallback) {
        try {
            if (Gdx.files.internal(path).exists()) {
                Texture tex = new Texture(Gdx.files.internal(path));
                tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
                textures.put(key, tex);
                regions.put(key, new TextureRegion(tex));
                return;
            }
        } catch (Exception ignored) {}
    }

//    private void loadSpriteSheets() {
//        Texture gojoSheet = loadSheetWithBgRemoval(
//                "gojo_sprites.png",
//                COL_GOJO_BG, 20);
//        if (gojoSheet != null) {
//            textures.put("sheet_gojo", gojoSheet);
//            sliceGojoAnimations(gojoSheet);
//        }
//
//        Texture tojiSheet = loadSheetWithBgRemoval(
//                "toji_sprites.png",
//                COL_TOJI_BG, 20);
//        if (tojiSheet != null) {
//            textures.put("sheet_toji", tojiSheet);
//            sliceTojiAnimations(tojiSheet);
//        }
//
//        Texture sukunaSheet = loadSheetWithBgRemoval(
//                "sukuna_sprites.png",
//                COL_SUKUNA_BG, 15);
//        if (sukunaSheet != null) {
//            textures.put("sheet_sukuna", sukunaSheet);
//            sliceSukunaAnimations(sukunaSheet);
//        }
//
//        Texture spiritSheet = loadSheetWithBgRemoval("spirits_sprites_2.png", 0xBCC8C2, 20);
//        if (spiritSheet != null) {
//            textures.put("sheet_spirit", spiritSheet);
//            sliceSpiritAnimations(spiritSheet);
//        }
//    }

    private void cleanFullAtlas(TextureAtlas atlas) {
        int[] bgColors = {
            0x009900FF, // Sukuna
            0x1C3C7CFF, // Toji
            0xBAC9C2FF, // Spirits
            0x494B74FF  // Gojo
        };
        int tolerance = 12;

        Texture atlasTexture = atlas.getTextures().first();
        if (!atlasTexture.getTextureData().isPrepared()) {
            atlasTexture.getTextureData().prepare();
        }

        Pixmap src = atlasTexture.getTextureData().consumePixmap();
        Pixmap dst = new Pixmap(src.getWidth(), src.getHeight(), Pixmap.Format.RGBA8888);

        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int pixel = src.getPixel(x, y);
                int r = (pixel >> 24) & 0xFF;
                int g = (pixel >> 16) & 0xFF;
                int b = (pixel >>  8) & 0xFF;

                boolean isAnyBg = false;
                for (int bgColor : bgColors) {
                    int bgR = (bgColor >> 24) & 0xFF;
                    int bgG = (bgColor >> 16) & 0xFF;
                    int bgB = (bgColor >>  8) & 0xFF;

                    if (Math.abs(r - bgR) <= tolerance &&
                        Math.abs(g - bgG) <= tolerance &&
                        Math.abs(b - bgB) <= tolerance) {
                        isAnyBg = true;
                        break;
                    }
                }

                dst.drawPixel(x, y, isAnyBg ? 0x00000000 : pixel);
            }
        }

        Texture cleanTexture = new Texture(dst);
        cleanTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        for (TextureAtlas.AtlasRegion region : atlas.getRegions()) {
            region.setTexture(cleanTexture);
        }

        src.dispose();
        dst.dispose();
    }

//    private Texture loadSheetWithBgRemoval(String path, int bgColor, int tolerance) {
//        try {
//            if (!Gdx.files.internal(path).exists()) return null;
//            Pixmap src = new Pixmap(Gdx.files.internal(path));
//            Pixmap dst = new Pixmap(src.getWidth(), src.getHeight(), Pixmap.Format.RGBA8888);
//
//            int bgR = (bgColor >> 24) & 0xFF;
//            int bgG = (bgColor >> 16) & 0xFF;
//            int bgB = (bgColor >>  8) & 0xFF;
//
//            for (int y = 0; y < src.getHeight(); y++) {
//                for (int x = 0; x < src.getWidth(); x++) {
//                    int pixel = src.getPixel(x, y);
//                    int r = (pixel >> 24) & 0xFF;
//                    int g = (pixel >> 16) & 0xFF;
//                    int b = (pixel >>  8) & 0xFF;
//
//                    boolean isBg = Math.abs(r - bgR) <= tolerance
//                            && Math.abs(g - bgG) <= tolerance
//                            && Math.abs(b - bgB) <= tolerance;
//
//                    dst.drawPixel(x, y, isBg ? 0x00000000 : pixel);
//                }
//            }
//
//            Texture tex = new Texture(dst);
//            tex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
//            src.dispose();
//            dst.dispose();
//            return tex;
//
//        } catch (Exception e) {
//            Gdx.app.error("ResourceManager", "Error loading sheet: " + path, e);
//            return null;
//        }
//    }
//
//    //ESTA PARTE CASI ME MUERO YENDO NUMERO A NUMERO CCAMBIANDO
//    private void sliceGojoAnimations(Texture sheet) {
//
//        int w = 30; int h = 67;
//        int sX = 0;
//        int sY = 15;
//        int gX = 2;
//        int gY = 22;
//        AnimationManager am = AnimationManager.getInstance();
//
//        am.register("gojo_idle", extractRow(sheet, 0, 0, 3, 27, h, sX, sY, -2, gY), 0.18f);
//        am.register("gojo_walk",   extractRow(sheet, 1, 0, 6, w, h, sX,sY , 2 , gY), 0.2f);
//        am.register("gojo_jump",   extractRow(sheet, 3, 0, 5, w, h, sX,sY , 6 , gY), 0.2f, Animation.PlayMode.NORMAL);
//        am.register("gojo_blue", extractRow(sheet, 5, 0, 3, 45, h, -2, sY, 0, 26), 0.15f, Animation.PlayMode.NORMAL);
//        am.register("gojo_red",    extractRow(sheet, 6, 0, 4, w, h, 10,sY , 10 , 27), 0.12f, Animation.PlayMode.NORMAL);
//        am.register("gojo_purple", extractRow(sheet, 7, 5, 5, 48, h, 22,sY ,  -3, 28), 0.2f, Animation.PlayMode.NORMAL);
//        am.register("gojo_domain", extractRow(sheet, 8, 8, 7, w, h, -5,18 , 3 , 28), 0.15f, Animation.PlayMode.NORMAL);
//    }
//
//    private void sliceTojiAnimations(Texture sheet) {
//        int w = 50; int h = 77;    int sX = 40;
//        int sY = 8;
//        int gX = 2;
//        int gY = 29;
//        AnimationManager am = AnimationManager.getInstance();
//
//        am.register("toji_idle",     extractRow(sheet, 2, 1, 6, w, h, 25,14 , 4 , gY), 0.18f);
//        am.register("toji_walk",     extractRow(sheet, 3, 1, 7, w, h, 20,sY , 5 , gY), 0.15f);
//        am.register("toji_attack",   extractRow(sheet, 7, 0, 7, 75, h, -30, 14 , 2, 25), 0.09f ,Animation.PlayMode.NORMAL);
//    }
//
//    private void sliceSukunaAnimations(Texture sheet) {
//
//        int w = 75; int h = 100;    int sX = 5;
//        int sY = 22;
//        int gX = 2;
//        int gY = 10;
//        AnimationManager am = AnimationManager.getInstance();
//
//        am.register("sukuna_idle",   extractRow(sheet, 0, 1, 6, 55, h, -29,sY , 1 , gY), 0.23f);
//        am.register("sukuna_walk",   extractRow(sheet, 1, 1, 7, 45, h, -8,sY , 2 , gY), 0.2f);
//        am.register("sukuna_slash",  extractRow(sheet, 5, 4, 6, w, h,14,sY, -3 , 13), 0.16f, Animation.PlayMode.NORMAL);
//    }
//
//    private void sliceSpiritAnimations(Texture sheet) {
//        AnimationManager am = AnimationManager.getInstance();
//
//        int w = 60; int h = 80;    int sX = 5;
//        int sY = 22;
//        int gX = 0;
//        int gY = -11;
//        am.register("spirit_idle", extractRow(sheet, 1, 0, 4, w, h, 40, sY, gX, -30), 0.16f);
//        am.register("spirit_walk", extractRow(sheet, 2, 0, 6, w, h, 25, sY, 3, gY), 0.15f);
//        am.register("spirit_attack", extractRow(sheet, 3, 0, 7, 75, h, -55, 0, -5, 2), 0.16f, Animation.PlayMode.NORMAL);
//    }
//    private Array<TextureRegion> extractRow(Texture sheet, int row, int startCol, int count,
//                                            int fw, int fh, int startX, int startY, int gapX, int gapY) {
//        Array<TextureRegion> frames = new Array<>();
//        for (int i = 0; i < count; i++) {
//            int x = startX + (startCol + i) * (fw + gapX);
//            int y = startY + row * (fh + gapY);
//
//            if (x + fw <= sheet.getWidth() && y + fh <= sheet.getHeight()) {
//                frames.add(new TextureRegion(sheet, x, y, fw, fh));
//            }
//        }
//        return frames;
//    }

    private void createProceduralTextures() {
        textures.put("pixel_white", createSolidTexture(1,   1,   Color.WHITE));
        textures.put("pixel_black", createSolidTexture(1,   1,   Color.BLACK));
        textures.put("bg_sky",      createGradientTexture(800, 480,
                new Color(0.00f, 0f, 0.28f, 1f),
                new Color(0.08f, 0f, 0.20f, 1f)));
        textures.put("platform",    createSolidTexture(64, 16, new Color(0.2f, 0.1f, 0.3f, 1f)));
        textures.put("ground",      createSolidTexture(800, 16, new Color(0.15f, 0.05f, 0.25f, 1f)));
        textures.put("cutin_toji", new Texture(Gdx.files.internal("gojovstoji.png")));
        textures.put("cutin_sukuna", new Texture(Gdx.files.internal("gojovssukuna.jpg")));
    }

    private Texture createSolidTexture(int w, int h, Color color) {
        Pixmap pm = new Pixmap(w, h, Pixmap.Format.RGBA8888);
        pm.setColor(color); pm.fill();
        Texture t = new Texture(pm); pm.dispose();
        return t;
    }

    private Texture createGradientTexture(int w, int h, Color top, Color bottom) {
        Pixmap pm = new Pixmap(w, h, Pixmap.Format.RGBA8888);
        for (int y = 0; y < h; y++) {
            float t = (float) y / h;
            pm.setColor(top.r+(bottom.r-top.r)*t, top.g+(bottom.g-top.g)*t,
                    top.b+(bottom.b-top.b)*t, 1f);
            pm.drawLine(0, y, w-1, y);
        }
        Texture tex = new Texture(pm); pm.dispose();
        return tex;
    }

    public void stopBackgroundMusic() {
        AudioManager audioMgr = AudioManager.getInstance();
        audioMgr.stopMusic();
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

    public Texture       getTexture(String key) { return textures.get(key); }
    public TextureRegion getRegion(String key)  { return regions.get(key); }
    public BitmapFont    getTitleFont()          { return titleFont; }
    public BitmapFont    getUiFont()             { return uiFont; }
    public BitmapFont    getSmallFont()          { return smallFont; }

    @Override
    public void dispose() {
        for (Texture t : textures.values()) t.dispose();
        textures.clear(); regions.clear();
        AnimationManager.getInstance().dispose();
        if (titleFont != null) titleFont.dispose();
        if (uiFont    != null) uiFont.dispose();
        if (smallFont != null) smallFont.dispose();
    }
}
