package ee.taltech.iti0301.game.objects.book;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import ee.taltech.iti0301.game.objects.ObjectToInteract;
import ee.taltech.iti0301.game.render.object_render.RenderableObject;

public class DeadCaptainBody extends ObjectToInteract implements RenderableObject {
    private final Texture texture;

    public DeadCaptainBody(float x, float y) {
        super(x, y);
        this.texture = new Texture("DeadBody.png");
    }

    @Override
    public void startInteraction() {}

    @Override
    public void render(SpriteBatch batch) {
        batch.draw(texture, position.x, position.y, 52, 16);
    }

    @Override
    public String getHint() {
        return "";
    }

    @Override
    public void update(float delta) {
    }
}
