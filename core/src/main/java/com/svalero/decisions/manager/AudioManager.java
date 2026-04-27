package com.svalero.decisions.manager;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import java.util.HashMap;
import java.util.Map;

public class AudioManager {
    private static AudioManager instance;
    private Music backgroundMusic;
    private Map<String, Sound> sounds = new HashMap<>();

    private AudioManager() {}

    public static AudioManager getInstance() {
        if (instance == null) instance = new AudioManager();
        return instance;
    }

    public void load() {
        try {
            loadSound("domain", "sounds/domain-expansion.ogg");
            loadSound("blue", "sounds/ao.ogg");
            loadSound("red", "sounds/aka.ogg");
            loadSound("purple", "sounds/murasaki.ogg");
            loadSound("toji_attack", "sounds/toji_attack.ogg");
            loadSound("sukuna_attack", "sounds/sukuna_attack.ogg");
            loadMusic("sounds/background.ogg");

    }catch (Exception e){
            System.err.println(e.getMessage());
        }
    }
    private void loadSound(String key, String path) {
        if (Gdx.files.internal(path).exists()) {
            sounds.put(key, Gdx.audio.newSound(Gdx.files.internal(path)));
        } else {
            System.err.println("ERROR: Falta sonido " + path);
        }
    }

    public void loadMusic(String path) {
        if (Gdx.files.internal(path).exists()) {
            backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal(path));
            backgroundMusic.setLooping(true);

            float vol = ConfigurationManager.getInstance().getMasterVolume();
            backgroundMusic.setVolume(vol);

            System.out.println("Música cargada: " + path);
        } else {
            System.err.println("ERROR: Falta música " + path);
        }
    }
    public void playMusic() {
        if (backgroundMusic != null) {
            float vol = ConfigurationManager.getInstance().getMasterVolume();
            backgroundMusic.setVolume(vol);
            backgroundMusic.play();
        }
    }
    public void updateMusicVolume() {
        if (backgroundMusic != null) {
            float vol = ConfigurationManager.getInstance().getMasterVolume();
            backgroundMusic.setVolume(vol);
            System.out.println("EXITO: Volumen actualizado a: " + vol);
        } else {
            System.out.println("ERROR: backgroundMusic es NULL en el Manager");
        }
    }

    public void playSound(String key) {
        Sound s = sounds.get(key);
        float vol = ConfigurationManager.getInstance().getMasterVolume();
        System.out.println("Intentando sonar: " + key + " a volumen: " + vol);
        if (s != null) {
            s.play(vol);
        } else  {
            System.err.println("ERROR: Falta sonido " + key);
        }
    }

    public void stopMusic() { backgroundMusic.stop(); }
}
