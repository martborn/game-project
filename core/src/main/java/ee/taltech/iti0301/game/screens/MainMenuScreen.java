package ee.taltech.iti0301.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import ee.taltech.iti0301.game.Core;
import com.badlogic.gdx.audio.Music;

public class MainMenuScreen implements Screen {
    private Core game;
    private Stage stage;
    private Skin skin;
    private Texture background;
    private Viewport viewport;
    private Music backgroundMusic;

    private static final float MENU_WIDTH = 1920;
    private static final float MENU_HEIGHT = 1080;

    public MainMenuScreen(Core game) {
        this.game = game;

        viewport = new StretchViewport(MENU_WIDTH, MENU_HEIGHT);
        stage = new Stage(viewport);
        Gdx.input.setInputProcessor(stage);

        skin = new Skin(Gdx.files.internal("uiskin.json"));
        background = new Texture("KPSDmenu2.png");

        backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal("KPSDost.mp3"));
        backgroundMusic.setLooping(true);
        backgroundMusic.setVolume(game.musicVolume);
        backgroundMusic.play();

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        TextButton playButton = new TextButton("Play", skin);
        playButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new EntryScreen(game));
            }
        });

        TextButton exitButton = new TextButton("Exit", skin);
        exitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });
        TextButton settingsButton = new TextButton("Settings", skin);
        settingsButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new SettingsScreen(game, backgroundMusic));
            }
        });


        table.add(playButton).width(300).height(35).padBottom(20).row();
        table.add(settingsButton).width(300).height(35).padBottom(20).row();
        table.add(exitButton).width(300).height(35).padBottom(20).row();

    }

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

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
        skin.dispose();
        background.dispose();
        backgroundMusic.dispose();
    }

    @Override public void show() {
        backgroundMusic.setVolume(game.musicVolume);
    }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {
        backgroundMusic.stop();
    }
}
