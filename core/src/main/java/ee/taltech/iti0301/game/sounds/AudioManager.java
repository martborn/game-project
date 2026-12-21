package ee.taltech.iti0301.game.sounds;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Timer;
import ee.taltech.iti0301.game.Core;

public class AudioManager {

    private static final AudioManager INSTANCE = new AudioManager();

    private final AssetManager assetManager;
    private Music backgroundMusic;
    private Music finalBossMusic;
    private Sound playerGotHit;
    private Sound swordAttack;
    private Sound roar;
    private Sound dodge;
    private Sound walk;
    private Sound finalBossDeath;
    private Sound finalBossFireAttack;
    private Sound finalBossShockwave;
    private Sound heal;
    private float soundsVolume;
    private float musicVolume;

    private boolean walkBlocked = false;
    private static final float STEP_DURATION = 0.5f;

    private AudioManager() {
        assetManager = new AssetManager();
    }

    private boolean musicEnabled = true;

    public static AudioManager getInstance() {
        return INSTANCE;
    }

    public void loadAssets() {
        // Load audio assets using AssetManager
        assetManager.load("Sounds/burn.wav", Sound.class);
        assetManager.load("Sounds/slash.wav", Sound.class);
        assetManager.load("Sounds/roar.wav", Sound.class);
        assetManager.load("Sounds/background.mp3", Music.class);
        assetManager.load("Sounds/FinalbossSound/finalboss_dead.mp3", Sound.class);
        assetManager.load("Sounds/FinalbossSound/finalboss_fire_attack.mp3", Sound.class);
        assetManager.load("Sounds/FinalbossSound/finalboss_shockwave.mp3", Sound.class);
        assetManager.load("Sounds/FinalbossSound/finalboss_music.mp3", Music.class);
        assetManager.load("Sounds/dodge.mp3", Sound.class);
        assetManager.load("Sounds/walk.mp3", Sound.class);
        assetManager.load("Sounds/heal.mp3", Sound.class);

        assetManager.finishLoading();

        dodge = assetManager.get("Sounds/dodge.mp3", Sound.class);
        walk = assetManager.get("Sounds/walk.mp3", Sound.class);
        playerGotHit = assetManager.get("Sounds/burn.wav");
        swordAttack = assetManager.get("Sounds/slash.wav");
        roar = assetManager.get("Sounds/roar.wav");
        backgroundMusic = assetManager.get("Sounds/background.mp3", Music.class);
        finalBossDeath = assetManager.get("Sounds/FinalbossSound/finalboss_dead.mp3", Sound.class);
        finalBossFireAttack = assetManager.get("Sounds/FinalbossSound/finalboss_fire_attack.mp3", Sound.class);
        finalBossShockwave = assetManager.get("Sounds/FinalbossSound/finalboss_shockwave.mp3", Sound.class);
        finalBossMusic = assetManager.get("Sounds/FinalbossSound/finalboss_music.mp3", Music.class);
        heal = assetManager.get("Sounds/heal.mp3", Sound.class);

        Core core = (Core) Gdx.app.getApplicationListener();
        soundsVolume = core.sfxVolume;
        musicVolume = core.musicVolume;

        finalBossMusic.setLooping(true);
        finalBossMusic.setVolume(musicVolume * 2);

        backgroundMusic.setLooping(true);
        backgroundMusic.setVolume(musicVolume);
    }

    public void setMusicVolume(float volume) {
        musicVolume = MathUtils.clamp(volume, 0f, 1f);
        if (backgroundMusic != null) {
            backgroundMusic.setVolume(musicVolume);
        }
    }

    public void setSoundVolume(float volume) {
        soundsVolume = MathUtils.clamp(volume, 0f, 1f);
    }

    public void playDodge() {
        dodge.play(soundsVolume, 1.5f, 0f);
    }

    public void playWalk() {
        if (walkBlocked) return;
        walkBlocked = true;

        walk.play(soundsVolume);

        Timer.schedule(new Timer.Task() {
            @Override
            public void run() {
                walkBlocked = false;
            }
        }, STEP_DURATION);
    }

    public void playHeal() {
        heal.play(soundsVolume * 1.5f);
    }

    public void playPlayerGotHit() {
        playerGotHit.play(soundsVolume * 3.0f);
    }

    public void playSwordAttack() {
        swordAttack.play(soundsVolume);
    }

    public void playBackgroundMusic() {
        if (!musicEnabled) return;
        if (backgroundMusic != null && !backgroundMusic.isPlaying()) {
            backgroundMusic.play();
        }
    }

    public void playRoar() {
        roar.play(soundsVolume * 0.2f);
    }

    public void playFinalBossDeath() {
        long id = finalBossDeath.play(soundsVolume);
        finalBossDeath.setPitch(id, 1.5f); // 1.5x speed — adjust to taste
    }

    public void playFinalBossFireAttack() {
        long id = finalBossFireAttack.play(soundsVolume * 0.25f);
        finalBossDeath.setPitch(id, 1.5f);
    }

    public void playFinalBossShockwave() { finalBossShockwave.play(soundsVolume); }

    public void playFinalBossMusic() {
        if (!musicEnabled) return;
        if (finalBossMusic != null && !finalBossMusic.isPlaying()) {
            finalBossMusic.play();
        }
    }

    public void stopBackgroundMusic() {
        if (backgroundMusic != null && backgroundMusic.isPlaying()) {
            backgroundMusic.stop();
        }
    }

    public void stopFinalBossMusic() {
        if (finalBossMusic != null && finalBossMusic.isPlaying()) {
            finalBossMusic.stop();
        }

        if (backgroundMusic != null && !backgroundMusic.isPlaying()) {
            backgroundMusic.play();
        }
    }


    public void dispose() {
    }

    public void stopAllMusic() {
        disableMusic();
        if (backgroundMusic != null) backgroundMusic.stop();
        if (finalBossMusic != null) finalBossMusic.stop();
    }


    public void enableMusic() {
        musicEnabled = true;
    }

    public void disableMusic() {
        musicEnabled = false;
    }


}
