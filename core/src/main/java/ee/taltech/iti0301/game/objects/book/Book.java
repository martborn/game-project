package ee.taltech.iti0301.game.objects.book;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import ee.taltech.iti0301.game.objects.ObjectToInteract;
import ee.taltech.iti0301.game.render.object_render.RenderableObject;

public class Book extends ObjectToInteract implements RenderableObject {
    private final Texture texture;

    public Book(float x, float y) {
        super(x, y);
        this.texture = new Texture("book1.png");
    }

    @Override
    public void startInteraction() {
        super.startInteraction();
        dialogueRenderer.setDialogue("Captain's diary", new String[]{
            "1.First chapter: April, 1021",
            "2.Today we received an order from the princess",
            "3.We must take all the children from the village",
            "4. ...and train them to kill dragons.",
            "5. I'm not sure if this is a good idea...",
            "6. Hearing the parents scream is killing me",
            "7. Good news, last village located in the center of our kingdom.",
            "8. It is near to a small pond.",
            "9. I can't do it anymore, to be honest.",
            "10. But I keep repeating to myself...",
            "11. Good soldiers follow orders",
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
