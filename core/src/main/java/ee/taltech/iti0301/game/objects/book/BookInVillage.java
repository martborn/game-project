package ee.taltech.iti0301.game.objects.book;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import ee.taltech.iti0301.game.objects.ObjectToInteract;
import ee.taltech.iti0301.game.render.object_render.RenderableObject;

public class BookInVillage extends ObjectToInteract implements RenderableObject {
    private final Texture texture;
    public BookInVillage(float x, float y) {
        super(x, y);
        this.texture = new Texture("book3.png");
    }

    @Override
    public void startInteraction() {
        super.startInteraction();
        dialogueRenderer.setDialogue("Book of a mother", new String[]{
            "1. May 1021...",
            "2. Today, a royal guard company arrived.",
            "3. They took all the children from our village...",
            "4. My husband tried to stop them",
            "5. They killed him instantly...",
            "6. Now I am completely alone...",
            "7. My son is in a military camp east of our village",
            "8. My husband is dead...",
            "9. *Unreadable — the ink is blurred by tears*",
            "10. Even after the dragon attacks, more were left behind.",
            "11. Now I have no reason to live..."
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
