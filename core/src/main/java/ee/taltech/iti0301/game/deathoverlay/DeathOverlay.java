package ee.taltech.iti0301.game.deathoverlay;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.audio.Sound;
import ee.taltech.iti0301.game.Core;
import ee.taltech.iti0301.game.MainHero;
import ee.taltech.iti0301.game.screens.MainMenuScreen;
import ee.taltech.iti0301.game.sounds.AudioManager;

public class DeathOverlay {

    public static final Vector2 POSITION_OF_THE_CASTLE = new Vector2(7871, 1175);
    public static final Vector2 POSITION_TO_VOID = new Vector2(2000, 2000);
    private boolean visible = false;
    private float alpha = 0f;
    private float textAlpha = 0f;
    private float textTimer = 0f;

    private BitmapFont font;
    private Texture darkOverlay;
    private float screenWidth;
    private float screenHeight;
    private Sound deathSound;
    private long soundId = -1;
    private boolean soundPlayed = false;
    private float sfxVolume = 0f;
    private float smokeOffset = 0f;
    private float optionTextAlpha = 0f;
    private final MainHero hero;

    public enum Choice { NONE, RESPAWN, MENU }
    private Choice choice = Choice.NONE;

    private static final String DEATH_TEXT = "YOU DIED";


    public DeathOverlay(MainHero hero) {
        font = generateFont("fonts/OptimusPrincepsSemiBold.ttf", 128, Color.RED);

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.BLACK);
        pixmap.fill();
        darkOverlay = new Texture(pixmap);
        pixmap.dispose();

        screenWidth = Gdx.graphics.getWidth();
        screenHeight = Gdx.graphics.getHeight();
        deathSound = Gdx.audio.newSound(Gdx.files.internal("Sounds/deathScreenSound.mp3"));
        this.hero = hero;
    }

    public void setSfxVolume(float volume) {
        this.sfxVolume = volume;
    }

    private BitmapFont generateFont(String path, int size, Color color) {
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal(path));
        FreeTypeFontParameter parameter = new FreeTypeFontParameter();
        parameter.size = size;
        parameter.color = color;
        parameter.magFilter = Texture.TextureFilter.Linear;
        parameter.minFilter = Texture.TextureFilter.Linear;
        BitmapFont font = generator.generateFont(parameter);
        generator.dispose();
        return font;
    }

    public void show() {
        visible = true;
        alpha = 0f;
        textAlpha = 0f;
        textTimer = 0f;
        smokeOffset = 0f;
        choice = Choice.NONE;
        if (!soundPlayed) {
            soundId = deathSound.play(sfxVolume);
            soundPlayed = true;
        }
    }

    public void update(float delta) {
        if (visible) {
            if (alpha < 1f) {
                alpha += delta * 0.75f;
            }
            if (textAlpha >= 0.99f && optionTextAlpha < 1f) {
                optionTextAlpha += delta * 0.5f;
            }

            textTimer += delta;
            textAlpha = Interpolation.fade.apply(MathUtils.clamp((textTimer - 1.5f) * 0.5f, 0f, 1f));
            smokeOffset += delta * 2f;
        }
    }

    public void render(SpriteBatch batch) {
        if (!visible) return;

        batch.setColor(0f, 0f, 0f, Math.min(alpha, 1f));
        batch.draw(darkOverlay, -1, -1, screenWidth + 2, screenHeight + 2);
        batch.setColor(1f, 1f, 1f, 1f);

        float noiseX = MathUtils.sin(smokeOffset) * 4f;
        float noiseY = MathUtils.cos(smokeOffset * 0.7f) * 2f;

        font.setColor(1, 0, 0, textAlpha);
        GlyphLayout layout = new GlyphLayout(font, DEATH_TEXT, font.getColor(), screenWidth, Align.center, false);
        font.draw(batch, layout, 0 + noiseX, screenHeight / 2f + 100 + noiseY);

        if (optionTextAlpha > 0f) {
            BitmapFont optionFont = generateFont("fonts/OptimusPrincepsSemiBold.ttf", 24, Color.LIGHT_GRAY);

            Color fadedGray = new Color(0.8f, 0.8f, 0.8f, MathUtils.clamp(optionTextAlpha, 0f, 1f));
            GlyphLayout o1 = new GlyphLayout(optionFont, "Press R to Respawn", fadedGray, screenWidth, Align.center, false);
            GlyphLayout o2 = new GlyphLayout(optionFont, "Press M for Menu", fadedGray, screenWidth, Align.center, false);

            optionFont.setColor(fadedGray);
            optionFont.draw(batch, o1, 0, screenHeight / 2f - 40);
            optionFont.draw(batch, o2, 0, screenHeight / 2f - 90);
            this.hero.setPosition(new Vector2(-9999, -9999));

        }
    }


    public void handleInput() {
        if (!visible || textAlpha < 0.99f) return;

        if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.R)) {
            choice = Choice.RESPAWN;
            visible = false;
        } else if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.M)) {
            choice = Choice.MENU;
            visible = false;
        }
    }

    public void applyChoice(MainHero hero, Core game) {
        switch (choice) {
            case RESPAWN:
                hero.respawnAt(POSITION_TO_VOID);

                AudioManager.getInstance().enableMusic(); // allowed
                AudioManager.getInstance().playBackgroundMusic();

                reset();
                break;
            case MENU:
                game.setIsGameRunning(false);
                game.setScreen(new MainMenuScreen(game));
                hero.setLastAlivePosition(POSITION_OF_THE_CASTLE);
                hero.setPosition(POSITION_OF_THE_CASTLE);
                hero.respawnAt(POSITION_TO_VOID);
                reset();
                break;
            default:
                break;
        }
    }

    public void reset() {
        visible = false;
        choice = Choice.NONE;
        alpha = 0f;
        textAlpha = 0f;
        textTimer = 0f;
        smokeOffset = 0f;
        optionTextAlpha = 0f;

        if (soundId != -1) {
            deathSound.stop(soundId);
            soundId = -1;
        }
        soundPlayed = false;
    }

    public boolean isVisible() {
        return visible;
    }

    public Choice getChoice() {
        return choice;
    }

    public void dispose() {
        font.dispose();
        darkOverlay.dispose();
        deathSound.dispose();
    }
}
