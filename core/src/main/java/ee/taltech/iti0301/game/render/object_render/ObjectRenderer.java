package ee.taltech.iti0301.game.render.object_render;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import ee.taltech.iti0301.game.MainHero;
import ee.taltech.iti0301.game.objects.ObjectToInteract;

import java.util.List;

public class ObjectRenderer {

    private final BitmapFont font = new BitmapFont();

    public void render(SpriteBatch batch, MainHero hero, List<ObjectToInteract> objects) {
        for (ObjectToInteract obj : objects) {
            if (obj instanceof RenderableObject) {
                ((RenderableObject) obj).render(batch);
            }

            float dist = hero.getPosition().dst(obj.getPosition());
            if (dist < 100f && !obj.getDialogueRenderer().isVisible()) {
                drawHint(batch, obj.getPosition().x + 25, obj.getPosition().y + 70, obj.getHint());
            }
        }
    }

    private void drawHint(SpriteBatch batch, float x, float y, String text) {
        font.setColor(Color.ORANGE);
        GlyphLayout layout = new GlyphLayout(font, text);
        font.draw(batch, layout, x - layout.width / 2, y);
    }

    public void dispose() {
        font.dispose();
    }
}
