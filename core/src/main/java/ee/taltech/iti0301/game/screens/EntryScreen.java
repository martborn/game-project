package ee.taltech.iti0301.game.screens;

import com.badlogic.gdx.*;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Align;
import ee.taltech.iti0301.game.Core;
import ee.taltech.iti0301.game.sounds.AudioManager;

public class EntryScreen implements Screen {

    private final Core game;
    private final SpriteBatch batch;
    private final OrthographicCamera camera;
    private final BitmapFont textFont;
    private final BitmapFont titleFont;
    private final BitmapFont hintFont;

    private float titleTimer = 0f;
    private float fadeOutAlpha = 0f;

    private final String[] lines = {
        "You.",
        "",
        "But one warrior shall rise.",
        "",
        "Many have failed.",
        "Heroes have tried.",
        "",
        "Villages turned to ashes.",
        "The skies burned red.",
        "",
        "Legends became whispers.",
        "Hope became myth.",
        "",
        "in a kingdom cursed by dragons...",
        "A long time ago,"
    };

    private float scrollY;
    private final float scrollSpeed = 50f;

    private boolean titleAppearing = false;
    private float titleAlpha = 0f;
    private final float titleTriggerTime = 46.0f;

    private Music introMusic;

    public EntryScreen(Core game) {
        this.game = game;
        this.batch = game.getBatch();
        this.camera = new OrthographicCamera(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        this.camera.setToOrtho(false);

        this.hintFont = generateFont(20, Color.WHITE);
        this.textFont = generateFont(36, Color.WHITE);
        this.titleFont = generateFont(48, Color.GOLD);

        this.scrollY = -Gdx.graphics.getHeight() - 200;

        introMusic = Gdx.audio.newMusic(Gdx.files.internal("Sounds/intro_theme.mp3"));
        introMusic.setVolume(game.musicVolume);
        introMusic.setLooping(false);
        introMusic.play();

        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                return true;
            }
        });
    }

    private BitmapFont generateFont(int size, Color color) {
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/OptimusPrincepsSemiBold.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = size;
        parameter.color = color;
        parameter.magFilter = Texture.TextureFilter.Linear;
        parameter.minFilter = Texture.TextureFilter.Linear;
        BitmapFont font = generator.generateFont(parameter);
        generator.dispose();
        return font;
    }

    @Override
    public void render(float delta) {
        scrollY += delta * scrollSpeed;

        // Skip on space
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) && !titleAppearing) {
            titleAppearing = true;
            titleAlpha = 1f;
            scrollY = Float.MAX_VALUE;
        }

        if (!titleAppearing && introMusic.getPosition() >= titleTriggerTime) {
            titleAppearing = true;
        }

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        float centerX = Gdx.graphics.getWidth() / 2f;

        for (int i = 0; i < lines.length; i++) {
            float lineY = scrollY + i * 60f;
            if (lineY < -100 || lineY > Gdx.graphics.getHeight() + 100) continue;

            float fadeStartY = Gdx.graphics.getHeight() * 0.55f;
            float fadeEndY = Gdx.graphics.getHeight() * 0.8f;

            float alpha = 1f;
            if (lineY > fadeStartY) {
                float t = (lineY - fadeStartY) / (fadeEndY - fadeStartY);
                alpha = 1f - MathUtils.clamp(t, 0f, 1f);
            }

            // when title comes.
            if (titleAppearing) {
                fadeOutAlpha += delta * 2.5f;
                alpha *= MathUtils.clamp(1f - fadeOutAlpha, 0f, 1f);
            }

            if (alpha <= 0.01f) continue;

            textFont.setColor(1f, 1f, 1f, alpha);
            GlyphLayout layout = new GlyphLayout(textFont, lines[i]);
            float x = centerX - layout.width / 2f;
            textFont.draw(batch, layout, x, lineY);
        }


        // Title
        if (titleAppearing) {
            titleAlpha += delta * 0.2f;
            if (titleAlpha > 1f) titleAlpha = 1f;

            titleTimer += delta;

            titleFont.setColor(1f, 0.84f, 0f, titleAlpha);
            GlyphLayout title = new GlyphLayout(titleFont,
                "KILLING THE PRINCESS,\nSAVING THE DRAGONS.",
                titleFont.getColor(),
                Gdx.graphics.getWidth(),
                Align.center,
                true
            );
            titleFont.draw(batch, title, 0, Gdx.graphics.getHeight() / 2f);

            // press enter appearing
            float baseAlpha = MathUtils.clamp((titleTimer - 2.0f) / 2.5f, 0f, 1f);
            if (baseAlpha > 0f) {
                float flicker = (MathUtils.sin(titleTimer * 1.5f) + 1f) / 2f;
                float alpha = baseAlpha * (0.5f + 0.5f * flicker);

                hintFont.setColor(1f, 1f, 1f, alpha);
                GlyphLayout hint = new GlyphLayout(hintFont, "Press ENTER to continue...");
                float x = (Gdx.graphics.getWidth() - hint.width) / 2f;
                float y = Gdx.graphics.getHeight() / 2f - 120f;
                hintFont.draw(batch, hint, x, y);
            }
        }

        batch.end();

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) && titleAlpha >= 1f) {
            Gdx.input.setInputProcessor(null);
            introMusic.stop();
            game.startGame();
        }
    }

    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override
    public void show() {
        AudioManager.getInstance().stopAllMusic();
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                return true;
            }
        });
    }

    @Override public void hide() {}

    @Override
    public void dispose() {
        textFont.dispose();
        titleFont.dispose();
        hintFont.dispose();
        if (introMusic != null) {
            introMusic.stop();
            introMusic.dispose();
        }
    }
}
