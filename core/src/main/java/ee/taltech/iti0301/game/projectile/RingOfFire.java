package ee.taltech.iti0301.game.projectile;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/**
 * Represents a ring of fire projectile that animates along a linear path from start to end.
 *
 * Handles its own animation timing, position interpolation, and rendering
 * Becomes inactive when the animation finishes
 */
public class RingOfFire {
    private Vector2 startPos;
    private Vector2 endPos;
    private Animation<TextureRegion> animation;
    private float stateTime = 0f;
    private boolean active = true;
    private float lifespan = 3.0f;

    private static final float PADDING = 50;
    private final int frameWidth, frameHeight;

    /**
     * Alternate constructor for headless usage.
     *
     * @param startPos Starting position of the projectile.
     * @param endPos The ending position of the projectile.
     */
    public RingOfFire(Vector2 startPos, Vector2 endPos) {
        this.startPos = new Vector2(startPos);
        this.endPos = new Vector2(endPos);
        this.stateTime = 0f;
        this.animation = null;
        this.frameWidth = 200;
        this.frameHeight = 200;
    }

    /**
     * Creates a new ring of fire with animation frames extracted from the given texture.
     *
     * @param fireTexture The texture containing the animation frames
     * @param startPos The starting position of the projectile.
     * @param endPos The ending position of the projectile.
     */
    public RingOfFire(Texture fireTexture, Vector2 startPos, Vector2 endPos) {
        this.startPos = new Vector2(startPos);
        this.endPos = new Vector2(endPos);
        this.animation = null;

        int frameCount = 5;
        this.frameWidth = fireTexture.getWidth() / frameCount;
        this.frameHeight = 200;

        TextureRegion[][] tmp = TextureRegion.split(fireTexture, frameWidth, frameHeight);
        TextureRegion[] frames = new TextureRegion[frameCount];
        System.arraycopy(tmp[0], 0, frames, 0, frameCount);

        animation = new Animation<>(0.1f, frames);
        animation.setPlayMode(Animation.PlayMode.LOOP);
    }

    /**
     * Updates the animation state of the projectile
     * Marks it as inactive once the animation completes
     *
     * @param delta Time elapsed since the last frame
     */
    public void update(float delta) {
        if (!active) return;
        stateTime += delta;
        if (stateTime >= lifespan) {
            active = false;
        }
    }

    /**
     * Renders the ring of fire at its current onterpolated position along the path.
     *
     * @param batch The sprite batch used for drawing.
     */
    public void render(Batch batch) {
        if (!active || animation == null) return;

        float alpha = stateTime / lifespan;

        // Interpolate position from start to end
        float currentX = startPos.x + alpha * (endPos.x - startPos.x);
        float currentY = startPos.y + alpha * (endPos.y - startPos.y);

        TextureRegion frame = animation.getKeyFrame(stateTime, false);

        float drawWidth = frame.getRegionWidth();
        float drawHeight = frame.getRegionHeight();

        // If shooting left, flip the drawing
        if (startPos.x > endPos.x) {
            batch.draw(frame, currentX + drawWidth, currentY, -drawWidth, drawHeight);
        } else {
            batch.draw(frame, currentX, currentY, drawWidth, drawHeight);
        }
    }

    /**
     * Define the hitbox of the projectile
     *
     * @return hitbox of the projectile
     */
    public Rectangle getHitbox() {
        Vector2 pos = getCurrentPosition();

        return new Rectangle(
            pos.x + PADDING,
            pos.y + PADDING,
            frameWidth - 2 * PADDING,
            frameHeight - 2 * PADDING
        );
    }

    /**
     * Gets the current position of the projectile based on interpolation between start and end point
     *
     * @return the current position of the projectile
     */
    public Vector2 getCurrentPosition() {
        float alpha = stateTime / lifespan;
        alpha = Math.min(alpha, 1f);
        float currentX = startPos.x + alpha * (endPos.x - startPos.x);
        float currentY = startPos.y + alpha * (endPos.y - startPos.y);
        return new Vector2(currentX, currentY);
    }

    public boolean isActive() {
        return active;
    }

}
