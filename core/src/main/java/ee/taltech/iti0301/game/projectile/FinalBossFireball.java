package ee.taltech.iti0301.game.projectile;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Rectangle;

/**
 * Represents a fireball projectile that animates along a linear path from start to end.
 *
 * Handles its own animation timing, position interpolation, and rendering.
 * Becomes inactive when the animation finishes.
 */
public class FinalBossFireball {
    private Vector2 startPos;
    private Vector2 endPos;
    private Animation<TextureRegion> animation;
    private float stateTime;
    private boolean active = true;
    private float animationDuration;

    /**
     * Alternate constructor for headless usage.
     *
     * @param startPos Starting position of the fireball.
     * @param endPos The ending position of the fireball.
     * @param animationDuration Fixed duration of animation in seconds.
     */
    public FinalBossFireball(Vector2 startPos, Vector2 endPos, float animationDuration) {
        this.startPos = new Vector2(startPos);
        this.endPos = new Vector2(endPos);
        this.animationDuration = animationDuration;
        this.stateTime = 0f;
        this.animation = null;
    }

    /**
     * Creates a new fireball with animation frames extracted from the given texture.
     *
     * @param fireTexture The texture containing the animation frames (assumed to be in a horizontal strip).
     * @param startPos The starting position of the fireball.
     * @param endPos The ending position of the fireball.
     */
    public FinalBossFireball(Texture fireTexture, Vector2 startPos, Vector2 endPos) {
        this.startPos = new Vector2(startPos);
        this.endPos = new Vector2(endPos);

        int frameCount = 5;
        int frameWidth = fireTexture.getWidth() / frameCount;
        int frameHeight = fireTexture.getHeight();

        TextureRegion[][] tmp = TextureRegion.split(fireTexture, frameWidth, frameHeight);
        TextureRegion[] frames = new TextureRegion[frameCount];
        System.arraycopy(tmp[0], 0, frames, 0, frameCount);

        animation = new Animation<>(0.1f, frames);
        animation.setPlayMode(Animation.PlayMode.NORMAL);
    }

    public Vector2 getStartPosition() {
        return startPos.cpy();
    }

    /**
     * Updates the animation state of the fireball.
     * Marks it as inactive once the animation completes.
     *
     * @param delta Time elapsed since the last frame (in seconds).
     */
    public void update(float delta) {
        if (!active) return;
        stateTime += delta;
        if (animation != null) {
            if (animation.isAnimationFinished(stateTime)) {
                active = false;
            }
        } else {
            // Use the dummy duration for headless simulation.
            if (stateTime >= animationDuration) {
                active = false;
            }
        }
    }

    /**
     * Renders the fireball at its current interpolated position along the path.
     *
     * @param batch The sprite batch used for drawing.
     */
    public void render(Batch batch) {
        if (!active) return;

        float animDuration = animation.getAnimationDuration();
        float alpha = stateTime / animDuration;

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

    public Rectangle getHitbox() {
        float duration = (animation != null) ? animation.getAnimationDuration() : animationDuration;
        float alpha = stateTime / duration;
        float currentX = startPos.x + alpha * (endPos.x - startPos.x);
        float currentY = startPos.y + alpha * (endPos.y - startPos.y);

        float width, height;
        if (animation != null) {
            width = animation.getKeyFrame(stateTime).getRegionWidth();
            height = animation.getKeyFrame(stateTime).getRegionHeight();
        } else {
            width = 64;
            height = 64;
        }

        return new Rectangle(currentX, currentY, width, height);
    }

    /**
     * Returns the current position of the fireball based on interpolation between start and end point.
     *
     * @return The current position of fireball as a Vector2.
     */
    public Vector2 getCurrentPosition() {
        float alpha = stateTime / animationDuration;
        float currentX = startPos.x + alpha * (endPos.x - startPos.x);
        float currentY = startPos.y + alpha * (endPos.y - startPos.y);
        return new Vector2(currentX, currentY);
    }

    public boolean isActive() {
        return active;
    }
}
