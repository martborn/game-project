package ee.taltech.iti0301.game.npclogic;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

public class FinalBossRenderer extends FinalBossLogic implements HealthBarDrawable {
    private Texture idleTexture, wanderingTexture, attackingTexture, dyingTexture, hurtTexture, fireTexture, shockwaveTexture, stompTexture;
    private Animation<TextureRegion> idleAnimation, wanderingAnimation, attackingAnimation, dyingAnimation, hurtAnimation, fireAnimation, stompAnimation;
    private int health;
    private int maxHealth;
    private float width = 512f;
    private float height = 314f;
    private boolean deathSoundPlayed = false;
    private boolean fireAttackSoundPlayed = false;
    private boolean shockwaveSoundPlayed = false;

    public FinalBossRenderer(float x, float y) {
        super(x, y);
        loadAnimations();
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
        idleTexture = new Texture(Gdx.files.internal("finalBoss/idle.png"));
        wanderingTexture = new Texture(Gdx.files.internal("finalBoss/walk.png"));
        attackingTexture = new Texture(Gdx.files.internal("finalBoss/fire_attack.png"));
        dyingTexture = new Texture(Gdx.files.internal("finalBoss/death.png"));
        hurtTexture = new Texture(Gdx.files.internal("finalBoss/hurt.png"));
        if (fireTexture != null) fireTexture.dispose();
        fireTexture = new Texture(Gdx.files.internal("finalBoss/fireball123.png"));
        stompTexture = new Texture(Gdx.files.internal("finalBoss/stomp.png"));
        shockwaveTexture = new Texture(Gdx.files.internal("finalBoss/shockwave.png"));
    }

    /**
     * Creates all dragon animations by slicing their respective textures.
     */
    private void createAnimations() {
        fireAnimation = createAnimation(fireTexture, 5, 0.2f);
        stompAnimation = createAnimation(stompTexture, 6, 0.2f);
        stompAnimation.setPlayMode(Animation.PlayMode.NORMAL);
        idleAnimation = createAnimation(idleTexture, 4, 0.3f);
        hurtAnimation = createAnimation(hurtTexture, 4, 0.2f);
        wanderingAnimation = createAnimation(wanderingTexture, 8, 0.1f);
        attackingAnimation = createAnimation(attackingTexture, 7, 0.2f);
        dyingAnimation = createAnimation(dyingTexture, 10, 0.1f);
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

    @Override
    public Vector2 getPosition() {
        return position;
    }

    @Override
    public float getWidth() {
        return width;
    }

    @Override
    public float getHeight() {
        return height;
    }

    @Override
    public int getHealth() {
        return health;
    }

    @Override
    public int getMaxHealth() {
        return maxHealth;
    }

    public void setHealth(int health) {
        this.health = health;
    }

    public void setMaxHealth(int maxHealth) {
        this.maxHealth = maxHealth;
    }

    public boolean hasPlayedDeathSound() {
        return deathSoundPlayed;
    }

    public void markDeathSoundPlayed() {
        this.deathSoundPlayed = true;
    }

    public void resetAttackSounds() {
        fireAttackSoundPlayed = false;
        shockwaveSoundPlayed = false;
    }

    public boolean hasPlayedFireAttackSound() {
        return fireAttackSoundPlayed;
    }
    public void markFireAttackSoundPlayed() {
        fireAttackSoundPlayed = true;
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
            case RETURNING:
                frame = wanderingAnimation.getKeyFrame(stateTime, true);
                break;
            case FIREBALL_ATTACKING:
                frame = attackingAnimation.getKeyFrame(stateTime, true);
                break;
            case SHOCKWAVE_ATTACKING:
                frame = stompAnimation.getKeyFrame(stateTime, false);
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

        float drawX = facingRight ? position.x - width / 2f : position.x + width / 2f;

        batch.draw(
            frame,
            drawX, position.y,
            0, 0,
            width, height,
            facingRight ? 1f : -1f, 1f,
            0
        );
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
