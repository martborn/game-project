package ee.taltech.iti0301.game.objects.book;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import ee.taltech.iti0301.game.objects.ObjectToInteract;
import ee.taltech.iti0301.game.render.object_render.RenderableObject;

public class BookInCamp extends ObjectToInteract implements RenderableObject {
    private final Texture texture;

    public BookInCamp(float x, float y) {
        super(x, y);
        this.texture = new Texture("book2.png");
    }

    @Override
    public void startInteraction() {
        super.startInteraction();
        dialogueRenderer.setDialogue("Captain's dairy", new String[]{
            "1. June 1021...",
            "2. Our camp was attacked during the night...",
            "3. All the children were killed at the beginning...",
            "4. I heard how they were slaughtered...",
            "5. Perhaps I am the last one left...",
            "6. *Unreadable due to traces of blood*",
            "7. Dear Terese, I loved you so much...",
            "8. In these final moments, I can think only of you...",
            " *The book ends abruptly*",
        });
    }

    @Override
    public void render(SpriteBatch batch) {
        batch.draw(texture, position.x, position.y, 32, 32);
    }

    @Override
    public String getHint() {
        return "Press E to read";
    }

    @Override
    public void update(float delta) {
    }
}
