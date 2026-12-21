package ee.taltech.iti0301.game.screens.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.InputProcessor;
import ee.taltech.iti0301.game.Core;
import ee.taltech.iti0301.game.sounds.AudioManager;

public class ScreenUtils {

    public static void transitionTo(Core game, Screen nextScreen, InputProcessor input) {
        stopAllAudio();
        disposeCurrentScreen(game);
        game.setScreen(nextScreen);
        Gdx.input.setInputProcessor(input);
    }

    public static void transitionTo(Core game, Screen nextScreen) {
        stopAllAudio();
        disposeCurrentScreen(game);
        game.setScreen(nextScreen);
    }

    public static void stopAllAudio() {
        AudioManager audio = AudioManager.getInstance();
        Gdx.app.log("Audio", "Stopping all music");
        audio.stopBackgroundMusic();
        audio.stopFinalBossMusic();
    }


    public static void disposeCurrentScreen(Core game) {
        Screen current = game.getScreen();
        if (current != null) {
            current.dispose();
        }
    }
}
