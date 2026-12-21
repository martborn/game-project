package ee.taltech.iti0301.game.dialogue_system;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.utils.Align;

public class DialogueRenderer {

    private final Texture dialogueBox;
    private final BitmapFont font;
    private final BitmapFont nameFont;

    private int currentLineIndex = 0;

    private String speakerName = "";
    private String[] lines = new String[0];
    private int currentIndex = 0;
    private boolean visible = false;
    private boolean justOpened = false;


    public DialogueRenderer() {
        dialogueBox = new Texture("dialogue_box.png");

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/OptimusPrincepsSemiBold.ttf"));

        FreeTypeFontParameter param = new FreeTypeFontParameter();
        param.size = 24;
        param.color = Color.WHITE;
        font = generator.generateFont(param);

        FreeTypeFontParameter nameParam = new FreeTypeFontParameter();
        nameParam.size = 22;
        nameParam.color = Color.GOLD;
        nameFont = generator.generateFont(nameParam);

        generator.dispose();
    }

    public void setDialogue(String speaker, String[] dialogueLines) {
        this.speakerName = speaker;
        this.lines = dialogueLines;
        this.currentIndex = 0;
        this.visible = true;
        this.justOpened = true;
    }

    public void update() {
        if (!visible || lines.length == 0) return;

        if (justOpened) {
            if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.E)) {
                justOpened = false;
                return;
            }
            return;
        }

        if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.E)) {
            currentIndex++;
            if (currentIndex >= lines.length) {
                hide();
            }
        }
    }

    public void render(SpriteBatch batch) {
        if (!visible || lines.length == 0 || currentIndex >= lines.length) {
            return;
        }

        float boxWidth = 700f;
        float boxHeight = 150f;
        float x = (Gdx.graphics.getWidth() - boxWidth) / 2f;
        float y = 50;

        batch.draw(dialogueBox, x, y, boxWidth, boxHeight);

        // Speaker name with offset
        float nameX = x + 45f;
        float nameY = y + boxHeight - 27.5f;
        nameFont.setColor(Color.GOLDENROD);
        nameFont.draw(batch, speakerName, nameX, nameY);

        // Dialogue line with offset and wrapping
        GlyphLayout layout = new GlyphLayout(font, lines[currentIndex], Color.WHITE, boxWidth - 40, Align.center, true);
        font.draw(batch, layout, x + 20, y + boxHeight - 50);
    }

    public void hide() {
        visible = false;
        this.currentLineIndex = 0;
        this.justOpened = false;
    }

    public boolean isVisible() {
        return visible;
    }

    public void show() {
        this.justOpened = true;
        this.visible = true;
        currentLineIndex = 0;
    }

    public void dispose() {
        dialogueBox.dispose();
        font.dispose();
        nameFont.dispose();
    }
}
