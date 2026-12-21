package ee.taltech.iti0301.game.npclogic;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class DragonRenderer extends SmallDragonLogic implements HealthBarDrawable {
    private Texture idleTexture, wanderingTexture, attackingTexture, dyingTexture, hurtTexture, fireTexture;
    private Animation<TextureRegion> idleAnimation, wanderingAnimation, attackingAnimation, dyingAnimation, hurtAnimation, fireAnimation;
    private int health, maxHealth;
    private static final float SPRITE_WIDTH = 128f;
    private static final float SPRITE_HEIGHT = 83f;

    public DragonRenderer(float x, float y) {
        super(x, y);
        loadAnimations();
    }

    public void setHealth(int h) {
        this.health = h;
    }

    public void setMaxHealth(int m) {
        this.maxHealth = m;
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
        return SPRITE_WIDTH;
    }

    @Override
    public float getHeight() {
        return SPRITE_HEIGHT;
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
        idleTexture = new Texture(Gdx.files.internal("smallDragon/idle.png"));
        wanderingTexture = new Texture(Gdx.files.internal("smallDragon/walk.png"));
        attackingTexture = new Texture(Gdx.files.internal("smallDragon/attack.png"));
        dyingTexture = new Texture(Gdx.files.internal("smallDragon/death.png"));
        hurtTexture = new Texture(Gdx.files.internal("smallDragon/hurt.png"));
        fireTexture = new Texture(Gdx.files.internal("smallDragon/fireAttack.png"));
    }

    /**
     * Creates all dragon animations by slicing their respective textures.
     */
    private void createAnimations() {
        fireAnimation = createAnimation(fireTexture, 9, 0.1f);
        idleAnimation = createAnimation(idleTexture, 3, 0.1f);
        hurtAnimation = createAnimation(hurtTexture, 2, 0.1f);
        wanderingAnimation = createAnimation(wanderingTexture, 4, 0.1f);
        attackingAnimation = createAnimation(attackingTexture, 3, 0.3f);
        dyingAnimation = createAnimation(dyingTexture, 4, 0.1f);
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
     * get hitbox of the smalldragon
     * @return hitbox of the small dragon
     */
    public Rectangle getHitbox() {
        if (facingRight) {
            return new Rectangle(position.x + 25, position.y, 64, 35);
        } else {
            return new Rectangle(position.x + 40, position.y, 64, 35);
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
