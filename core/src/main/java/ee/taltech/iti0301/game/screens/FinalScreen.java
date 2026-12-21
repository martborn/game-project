package ee.taltech.iti0301.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Align;
import ee.taltech.iti0301.game.Core;

public class FinalScreen implements Screen {

    private final Core game;
    private final SpriteBatch batch;
    private final OrthographicCamera camera;
    private final BitmapFont font;
    private final BitmapFont questionFont;

    private float timer = 0f;
    private float fadeIn = 0f;
    private float fadeOut = 0f;
    private boolean showQuestion1 = false;
    private boolean showQuestion2 = false;
    private boolean fadingOut = false;
    private float finalFadeAlpha = 0f;
    private Texture blackPixel;

    public FinalScreen(Core game) {
        this.game = game;
        this.batch = game.getBatch();
        this.camera = new OrthographicCamera(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        this.camera.setToOrtho(false);

        this.font = generateFont(32, Color.WHITE);
        this.questionFont = generateFont(36, Color.LIGHT_GRAY);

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
        BitmapFont font = generator.generateFont(parameter);
        generator.dispose();
        return font;
    }

    private Texture getBlackPixel() {
        if (blackPixel == null) {
            Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            pixmap.setColor(Color.BLACK);
            pixmap.fill();
            blackPixel = new Texture(pixmap);
            pixmap.dispose();
        }
        return blackPixel;
    }

    @Override
    public void render(float delta) {
        timer += delta;

        if (!showQuestion1) {
            if (timer < 2f) {
                fadeIn = Interpolation.fade.apply(MathUtils.clamp(timer / 2f, 0f, 1f));
            } else if (timer > 5f && timer < 7f) {
                fadeOut = Interpolation.fade.apply(MathUtils.clamp((timer - 5f) / 2f, 0f, 1f));
            } else if (timer >= 7f) {
                showQuestion1 = true;
            }
        } else if (!showQuestion2 && timer >= 10f) {
            showQuestion2 = true;
        }

        if (!fadingOut && timer >= 15f) {
            fadingOut = true;
        }

        if (fadingOut) {
            finalFadeAlpha += delta * 0.5f;
            if (finalFadeAlpha >= 1f) {
                finalFadeAlpha = 1f;
                Gdx.input.setInputProcessor(null);
                game.setIsGameRunning(false);
                game.setScreen(new MainMenuScreen(game));
            }
        }

        if ((showQuestion2 && Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) || finalFadeAlpha >= 1f) {
            Gdx.input.setInputProcessor(null);
            game.setIsGameRunning(false);
            game.setScreen(new MainMenuScreen(game));
        }

        Gdx.gl.glClearColor(0, 0, 0, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        if (!showQuestion1) {
            font.setColor(1f, 1f, 1f, fadeIn * (1f - fadeOut));
            GlyphLayout layout = new GlyphLayout(font,
                "Thanks for playing our game.\n\nYou proved that you are the best...",
                font.getColor(), Gdx.graphics.getWidth(), Align.center, true);
            font.draw(batch, layout, 0, Gdx.graphics.getHeight() / 2f);
        }

        if (showQuestion1) {
            float alpha1 = Interpolation.fade.apply(MathUtils.clamp((timer - 7f) / 1.5f, 0f, 1f));
            questionFont.setColor(1f, 1f, 1f, alpha1);
            GlyphLayout q1 = new GlyphLayout(questionFont,
                "...but there is one question that you didn't answer yet...\nWho was your true enemy?",
                questionFont.getColor(), Gdx.graphics.getWidth(), Align.center, true);
            questionFont.draw(batch, q1, 0, Gdx.graphics.getHeight() / 2f + 50);
        }

        if (showQuestion2) {
            float alpha2 = Interpolation.fade.apply(MathUtils.clamp((timer - 10f) / 3f, 0f, 1f));
            questionFont.setColor(1f, 1f, 1f, alpha2);
            GlyphLayout q2 = new GlyphLayout(questionFont,
                "Perhaps it weren't the Dragons?",
                questionFont.getColor(), Gdx.graphics.getWidth(), Align.center, true);
            questionFont.draw(batch, q2, 0, Gdx.graphics.getHeight() / 2f - 50);
        }


        if (finalFadeAlpha > 0f) {
            batch.setColor(0f, 0f, 0f, finalFadeAlpha);
            batch.draw(getBlackPixel(), 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            batch.setColor(1f, 1f, 1f, 1f);
        }

        batch.end();
    }

    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void show() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        font.dispose();
        questionFont.dispose();
        if (blackPixel != null) blackPixel.dispose();
    }
}
