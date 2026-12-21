package ee.taltech.iti0301.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.SelectBox;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import ee.taltech.iti0301.game.Core;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import ee.taltech.iti0301.game.sounds.AudioManager;

/**
 * Settings screen where the user can adjust music and sound effect volumes,
 * change screen resolution, and return to the main menu.
 */
public class SettingsScreen implements Screen {
    private Core game;
    private Stage stage;
    private Skin skin;
    private Texture background;
    private Viewport viewport;

    private static final float MENU_WIDTH = 1920;
    private static final float MENU_HEIGHT = 1080;

    private Music backgroundMusic;
    private Sound testSound1;
    private Sound testSound2;

    /**
     * Constructor for the settings screen.
     * @param game The main game instance.
     * @param backgroundMusic The currently playing background music.
     */
    public SettingsScreen(Core game, Music backgroundMusic) {
        this.game = game;
        this.backgroundMusic = backgroundMusic;

        viewport = new StretchViewport(MENU_WIDTH, MENU_HEIGHT);
        stage = new Stage(viewport);
        Gdx.input.setInputProcessor(stage);

        skin = new Skin(Gdx.files.internal("uiskin.json"));
        background = new Texture("KPSD.jpg");

        // Load test sounds for SFX volume preview
        testSound1 = Gdx.audio.newSound(Gdx.files.internal("KPSDost.mp3"));
        testSound2 = Gdx.audio.newSound(Gdx.files.internal("testBell.mp3"));

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        // Music volume label and slider
        Label musicLabel = new Label("Music Volume", skin);
        Slider musicSlider = new Slider(0, 1, 0.01f, false, skin);
        musicSlider.setValue(game.musicVolume);
        musicSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                // Write new volume level in Core.
                game.musicVolume = musicSlider.getValue();
                AudioManager.getInstance().setMusicVolume(musicSlider.getValue());
                backgroundMusic.setVolume(game.musicVolume);
            }
        });

        // SFX volume label and slider
        Label sfxLabel = new Label("SFX Volume", skin);
        Slider sfxSlider = new Slider(0, 1, 0.01f, false, skin);
        // Take current volume level from Core.
        sfxSlider.setValue(game.sfxVolume);
        sfxSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                float newSfxVolume = sfxSlider.getValue();
                if (Math.abs(newSfxVolume - game.sfxVolume) > 0.01f) {
                    game.sfxVolume = newSfxVolume;
                    AudioManager.getInstance().setSoundVolume(newSfxVolume);
                    testSound2.stop();
                    testSound2.play(game.sfxVolume);
                }
            }
        });

        // Screen resolution selection
        Label resolutionLabel = new Label("Screen Resolution", skin);
        SelectBox<String> resolutionBox = new SelectBox<>(skin);
        resolutionBox.setItems("1920x1080", "1280x720", "800x600");
        resolutionBox.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                String selected = resolutionBox.getSelected();
                if (selected.equals("1920x1080")) Gdx.graphics.setWindowedMode(1920, 1080);
                if (selected.equals("1280x720")) Gdx.graphics.setWindowedMode(1280, 720);
                if (selected.equals("800x600")) Gdx.graphics.setWindowedMode(800, 600);
            }
        });

        // Back button to return to the main menu
        TextButton backButton = new TextButton("Back", skin);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // Before changing the screen, apply the current music volume
                backgroundMusic.setVolume(game.musicVolume);
                game.setScreen(new MainMenuScreen(game));
                dispose();
            }
        });

        // Add all UI elements to the layout table
        table.add(musicLabel).padBottom(5).row();
        table.add(musicSlider).width(400).padBottom(30).row();

        table.add(sfxLabel).padBottom(5).row();
        table.add(sfxSlider).width(400).padBottom(30).row();

        table.add(resolutionLabel).padBottom(5).row();
        table.add(resolutionBox).width(300).padBottom(30).row();

        table.add(backButton).width(300).height(50).padBottom(20).row();
    }

    /**
     * Renders the screen every frame.
     * @param delta Time elapsed since the last frame.
     */
    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.getViewport().apply();

        game.getBatch().begin();
        game.getBatch().draw(background, 0, 0, MENU_WIDTH, MENU_HEIGHT);
        game.getBatch().end();

        stage.act(delta);
        stage.draw();
    }

    /**
     * Called when the screen size changes.
     * @param width New width.
     * @param height New height.
     */
    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
        skin.dispose();
        background.dispose();
        testSound1.dispose();
        testSound2.dispose();
    }

    @Override public void show() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
