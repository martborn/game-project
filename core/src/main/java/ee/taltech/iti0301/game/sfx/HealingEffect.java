package ee.taltech.iti0301.game.sfx;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.MathUtils;

public class HealingEffect {

    private static final float DURATION = 1.2f;
    private static final float SPEED_Y = 40f;
    private static final float SPEED_X_RANGE = 20f;
    private static final float ROTATION_SPEED = 90f; // degrees per second

    private final Texture heartTexture;
    private final Vector2 position;
    private final float speedX;
    private float timer = 0f;
    private float rotation = 0f;
    private boolean finished = false;

    public HealingEffect(Vector2 startPos) {
        this.heartTexture = new Texture("pixel-heart-32x32.png");
        this.position = new Vector2(startPos);
        this.speedX = MathUtils.random(-SPEED_X_RANGE, SPEED_X_RANGE);
    }

    public void update(float delta) {
        timer += delta;
        if (timer >= DURATION) {
            finished = true;
            return;
        }

        // Up and move hearts
        position.y += SPEED_Y * delta;
        position.x += speedX * delta;

        // Spinning effects.
        rotation += ROTATION_SPEED * delta;
    }

    public void render(Batch batch) {
        float alpha = 1f - (timer / DURATION);
        float size = 32f;
        float origin = size / 2f;

        batch.setColor(1f, 1f, 1f, alpha);

        batch.draw(
            heartTexture,
            position.x - origin, position.y - origin,
            origin, origin,             // origin for rotation
            size, size,
            1f, 1f,                     // scale
            rotation,
            0, 0,
            heartTexture.getWidth(), heartTexture.getHeight(),
            false, false
        );

        batch.setColor(1f, 1f, 1f, 1f);
    }

    public boolean isFinished() {
        return finished;
    }

    public void dispose() {
        heartTexture.dispose();
    }
}
