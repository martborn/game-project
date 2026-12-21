package ee.taltech.iti0301.game.npclogic.princess;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class PrincessRenderer {

    private final Princess princess;
    private final Animation<TextureRegion> idleAnimation;
    private final Texture idleSheet;
    private float stateTime = 0f;

    public PrincessRenderer(Princess princess) {
        this.princess = princess;
        this.idleSheet = new Texture("Princess/Idle.png");

        TextureRegion[][] frames = TextureRegion.split(idleSheet, 128, 128);
        TextureRegion[] idleFrames = new TextureRegion[frames[0].length];
        System.arraycopy(frames[0], 0, idleFrames, 0, frames[0].length);

        this.idleAnimation = new Animation<>(0.2f, idleFrames);
    }

    public void render(SpriteBatch batch) {
        TextureRegion frame = idleAnimation.getKeyFrame(stateTime, true);

        float scale = 0.5f; // make sprite 2x smaller
        float drawWidth = frame.getRegionWidth() * scale;
        float drawHeight = frame.getRegionHeight() * scale;

        batch.draw(frame, princess.getPosition().x, princess.getPosition().y, drawWidth, drawHeight);
    }

    public void update(float delta) {
        stateTime += delta;
    }

    public void dispose() {
        idleSheet.dispose();
    }
}

