package ee.taltech.iti0301.game.npclogic;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class BigDragonRenderer extends BigDragonLogic implements HealthBarDrawable {
    private Texture idleTexture, wanderingTexture, attackingTexture, dyingTexture, hurtTexture, fireTexture;
    private Animation<TextureRegion> idleAnimation, wanderingAnimation, attackingAnimation, dyingAnimation, hurtAnimation, fireAnimation;
    private int health, maxHealth;
    private static final float SPRITEWIDTH = 200f;
    private static final float SPRITEHEIGHT = 200f;

    public BigDragonRenderer(float x, float y) {
        super(x, y);
        loadAnimations();
    }

    public void setHealth(int health) {
        this.health = health;
    }

    public void setMaxHealth(int max) {
        this.maxHealth = max;
    }

    @Override
    public int getHealth() {
        return health;
    }

    @Override
    public int getMaxHealth() {
        return maxHealth;
    }

    @Override
    public Vector2 getPosition() {
        return position;
    }

    @Override
    public float getWidth() {
        return SPRITEWIDTH;
    }

    @Override
    public float getHeight() {
        return SPRITEHEIGHT;
    }

    /**
     * Creates all dragon animations by slicing their respective textures.
     */
    private void loadAnimations() {
        loadTextures();
        createAnimations();
    }

    /**
     * Loads all required textures from disk.
     * Should be called before creating animations.
     */
    private void loadTextures() {
        idleTexture = new Texture(Gdx.files.internal("dragon/idle.png"));
        wanderingTexture = new Texture(Gdx.files.internal("dragon/walk.png"));
        attackingTexture = new Texture(Gdx.files.internal("dragon/attack.png"));
        dyingTexture = new Texture(Gdx.files.internal("dragon/death.png"));
        hurtTexture = new Texture(Gdx.files.internal("dragon/hurt.png"));
        fireTexture = new Texture(Gdx.files.internal("dragon/fire.png"));
    }

    /**
     * Creates all dragon animations by slicing their respective textures.
     */
    private void createAnimations() {
        fireAnimation = createAnimation(fireTexture, 6, 0.1f);
        idleAnimation = createAnimation(idleTexture, 3, 0.3f);
        hurtAnimation = createAnimation(hurtTexture, 2, 0.3f);
        wanderingAnimation = createAnimation(wanderingTexture, 5, 0.3f);
        attackingAnimation = createAnimation(attackingTexture, 4, 0.3f);
        dyingAnimation = createAnimation(dyingTexture, 5, 0.3f);
        dyingAnimation.setPlayMode(Animation.PlayMode.NORMAL);
    }

    /**
     * Creates an animation by slicing a texture into equal frames horizontally.
     *
     * @param texture The source texture containing animation frames.
     * @param frameCount The number of frames in the texture.
     * @param frameDuration Duration of each frame in seconds.
     * @return An Animation<TextureRegion> object ready to be used.
     */
    private Animation<TextureRegion> createAnimation(Texture texture, int frameCount, float frameDuration) {
        int frameWidth = texture.getWidth() / frameCount;
        int frameHeight = texture.getHeight();
        TextureRegion[][] tmp = TextureRegion.split(texture, frameWidth, frameHeight);
        TextureRegion[] frames = new TextureRegion[frameCount];
        System.arraycopy(tmp[0], 0, frames, 0, frameCount);
        return new Animation<>(frameDuration, frames);
    }

    /**
     * Renders the dragon's current animation frame based on its state and direction.
     *
     * @param batch The SpriteBatch used to draw the current frame.
     */
    public void render(Batch batch) {
        TextureRegion frame;
        // Choose animation based on current state
        switch (currentState) {
            case HURT:
                frame = hurtAnimation.getKeyFrame(stateTime, false);
                break;
            case WANDERING:
                frame = wanderingAnimation.getKeyFrame(stateTime, true);
                break;
            case ATTACKING:
                frame = attackingAnimation.getKeyFrame(stateTime, true);
                break;
            case DYING:
                frame = dyingAnimation.getKeyFrame(stateTime, false);
                break;
            case IDLE:
            default:
                frame = idleAnimation.getKeyFrame(stateTime, true);
                break;
        }

        float width = frame.getRegionWidth();
        float height = frame.getRegionHeight();

        if (!facingRight) {
            // Draw flipped: shift x by width and use negative width.
            batch.draw(frame, position.x + width, position.y, -width, height);
        } else {
            batch.draw(frame, position.x, position.y, width, height);
        }
    }

    /**
     * Get hitbox of the bigdragon
     * @return hitbox of the big dragon
     */
    public Rectangle getHitbox() {
        if (facingRight) {
            if (currentState == State.ATTACKING) {
                return new Rectangle(position.x + 100, position.y + 60, 70, 110);
            } else {
                return new Rectangle(position.x + 100, position.y + 60, 100, 70);
            }
        } else {
            if (currentState == State.ATTACKING) {
                return new Rectangle(position.x + 75, position.y + 60, 70, 110);
            } else {
                return new Rectangle(position.x + 50, position.y + 60, 100, 70);
            }
        }
    }

    public void dispose() {
        idleTexture.dispose();
        wanderingTexture.dispose();
        attackingTexture.dispose();
        dyingTexture.dispose();
        hurtTexture.dispose();
        fireTexture.dispose();
    }
}
