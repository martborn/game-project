package ee.taltech.iti0301.game.dialogue_system;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;

public class DialogueBox {

    private final BitmapFont font;
    private final Texture boxTexture;
    private Dialogue currentDialogue;
    private boolean visible = false;

    public DialogueBox() {
        this.font = new BitmapFont();
        font.getData().setScale(1.4f);
        font.setColor(Color.WHITE);
        boxTexture = new Texture("dialogue_box.png");
    }

    public void start(Dialogue dialogue) {
        this.currentDialogue = dialogue;
        this.currentDialogue.reset();
        visible = true;
    }

    public void update() {
        if (!visible || currentDialogue == null) return;

        if (Gdx.input.justTouched() || Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.E)) {
            if (currentDialogue.hasNext()) {
                currentDialogue.next();
            } else {
                visible = false;
            }
        }
    }

    public void render(SpriteBatch batch) {
        if (!visible || currentDialogue == null) return;

        float boxWidth = Gdx.graphics.getWidth() - 200f;
        float boxHeight = 150f;
        float x = 100f;
        float y = 50f;

        batch.draw(boxTexture, x, y, boxWidth, boxHeight);

        DialogueLine line = currentDialogue.getCurrentLine();

        // Speaker
        GlyphLayout nameLayout = new GlyphLayout(font, line.getSpeaker() + ":", Color.GOLD, boxWidth - 40, Align.left, false);
        font.draw(batch, nameLayout, x + 20, y + boxHeight - 20);

        // Text
        GlyphLayout textLayout = new GlyphLayout(font, line.getText(), Color.WHITE, boxWidth - 40, Align.left, true);
        font.draw(batch, textLayout, x + 20, y + boxHeight - 60);
    }

    public boolean isVisible() {
        return visible;
    }

    public void dispose() {
        font.dispose();
        boxTexture.dispose();
    }
}

