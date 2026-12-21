package ee.taltech.iti0301.game;


import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.badlogic.gdx.Gdx;
import ee.taltech.iti0301.game.sfx.HealingEffect;
import ee.taltech.iti0301.game.sounds.AudioManager;


public class MainHero {


    private final Vector2 position = new Vector2();
    private Vector2 lastAlivePosition = new Vector2(2000, 2000);
    private Texture idleTexture, runTexture, rollTexture, turnTexture, deathTexture, hitTexture, attackTexture;
    private Animation<TextureRegion> idleAnimation, runAnimation, rollAnimation, turnAnimation, deathAnimation, hitAnimation, attackAnimation;
    private float stateTime;
    private TextureRegion[] idleFrames, runFrames, rollFrames, turnFrames, deathFrames, hitFrames, attackFrames;
    private TextureRegion currentFrame;
    private Array<HealingEffect> healingEffects = new Array<>();

    private boolean isMoving = false;
    private boolean facingRight = true;
    private boolean isRolling = false;
    private boolean isTurning = false;
    private boolean isHit = false;
    private boolean isIdle = false; // New field
    private boolean isDead = false;
    private boolean isAttacking = false;

    private final Vector2 rollDirection = new Vector2();
    private int healthPoint = 5;
    private int potionCount = 5;
    private boolean isHealing = false;
    private float healingTimer = 0f;
    private static final float HEAL_DURATION = 0.4f;
    private static final int maxHealthPoint = 5;

    private float turnStateTime = 0f;
    private float hitTimer = 0f;
    private final float HIT_ANIMATION_DURATION = 0.2f;

    private float attackTimer = 0f;
    private int currentAttackId = 0;

    private float invulnerabilityTimer = 0f;
    private static final float INVULNERABILITY_DURATION = 0.5f;

    public int getNextAttackId() {
        return ++currentAttackId;
    }

    public float getAttackDuration() {
        return attackAnimation.getAnimationDuration();
    }

    public float getAttackTimer() {
        return attackTimer;
    }

    public int getCurrentAttackId() {
        return currentAttackId;
    }

    public boolean isDead() {
        return isDead;
    }

    public boolean isFacingRight() {
        return facingRight;
    }

    /**
     * Constructs a MainHero instance at the given world coordinates and loads all animations.
     *
     * @param x Initial X position.
     * @param y Initial Y position.
     */
    public MainHero(float x, float y) {
        try {
            loadTextures();
            createAnimations();
            position.set(x, y);
            stateTime = 0f;
        } catch (GdxRuntimeException e) {
            throw new GdxRuntimeException(e);
        }
    }

    private void loadTextures() {
        idleTexture = new Texture(Gdx.files.internal("_Idle.png"));
        runTexture = new Texture(Gdx.files.internal("_Run.png"));
        rollTexture = new Texture(Gdx.files.internal("_Roll.png"));
        deathTexture = new Texture(Gdx.files.internal("_Death.png"));
        hitTexture = new Texture(Gdx.files.internal("_Hit.png"));
        turnTexture = new Texture(Gdx.files.internal("_TurnAround.png"));
        attackTexture = new Texture(Gdx.files.internal("_Attack.png"));
    }

    private void createAnimations() {
        idleAnimation = createAnimation(idleTexture, 10, 0.1f);
        runAnimation = createAnimation(runTexture, 10, 0.1f);
        rollAnimation = createAnimation(rollTexture, 12, 0.05f);
        deathAnimation = createAnimation(deathTexture, 10, 0.1f);
        hitAnimation = createAnimation(hitTexture, 1, 0.1f);
        turnAnimation = createAnimation(turnTexture, 3, 0.05f);
        attackAnimation = createAnimation(attackTexture, 4, 0.08f);
    }

    /**
     * Helper method to create an animation from a sprite sheet texture.
     *
     * @param texture The texture to be split.
     * @param frameCount Number of frames in the animation.
     * @param frameDuration Time per frame (in seconds).
     * @return The resulting Animation<TextureRegion> object.
     */
    private Animation<TextureRegion> createAnimation(Texture texture, int frameCount, float frameDuration) {
        int frameWidth = texture.getWidth() / frameCount;
        int frameHeight = texture.getHeight();
        TextureRegion[][] tmp = TextureRegion.split(texture, frameWidth, frameHeight);
        TextureRegion[] frames = new TextureRegion[frameCount];
        System.arraycopy(tmp[0], 0, frames, 0, frameCount);
        return new Animation<>(frameDuration, frames);
    }

    public Animation<TextureRegion> getIdleAnimation() { return idleAnimation; }
    public Animation<TextureRegion> getRunAnimation() { return runAnimation; }
    public Animation<TextureRegion> getRollAnimation() { return rollAnimation; }
    public Animation<TextureRegion> getDeadAnimation() { return deathAnimation; }
    public Animation<TextureRegion> getHitAnimation() { return hitAnimation; }
    public Animation<TextureRegion> getTurnAnimation() { return turnAnimation; }
    public Animation<TextureRegion> getAttackAnimation() { return attackAnimation; }

    public Vector2 getPosition() {
        return position;
    }

    /**
     * Begins a roll movement in a given direction.
     *
     * @param direction The direction in which to roll.
     */
    public void startRoll(Vector2 direction) {
        if (!isDead && !isRolling) {
            AudioManager.getInstance().playDodge();
            isRolling = true;
            isTurning = false;
            stateTime = 0f;
            if (direction.len() > 0) {
                rollDirection.set(direction).nor();
                if (direction.x > 0) {
                    facingRight = true;
                } else if (direction.x < 0) {
                    facingRight = false;
                }
            } else {
                rollDirection.set(facingRight ? 1 : -1, 0);
            }
        }
    }

    /**
     *  Method for mainHero to start attacking.
     */
    public void startAttack() {
        if (canAttack()) {
            AudioManager.getInstance().playSwordAttack();
            isAttacking = true;
            attackTimer = 0f;
            currentAttackId = getNextAttackId();
        }
    }

    public void setAttacking(boolean attacking) {
        if (attacking && !isAttacking) {
            isAttacking = true;
            attackTimer = 0f;
        }
    }

    private boolean canDrinkPotion() {
        return !isHealing && !isDead && !isTurning && !isAttacking && !isRolling && !isMoving;
    }

    /**
     * Method to use potion and provide effects
     */
    public void usePotion() {
        if (potionCount > 0 && canDrinkPotion()) {
            AudioManager.getInstance().playHeal();
            potionCount--;
            isHealing = true;
            healingTimer = 0f;
            healthPoint = Math.min(healthPoint + 2, maxHealthPoint);


            // Effects of heart
            for (int i = 0; i < 4; i++) {
                Vector2 effectPos = new Vector2(
                    position.x + 32 + 20 + MathUtils.random(-16, 16),
                    position.y + 64 - 20 + MathUtils.random(0, 10)
                );
                healingEffects.add(new HealingEffect(effectPos));
            }
        }
    }
    /**
     * Renders the player using the appropriate animation frame based on the current state.
     *
     * @param batch The sprite batch used for rendering.
     * @param spacePressed Whether the space key is pressed (used externally).
     * @param yPressed Unused parameter (reserved for future input).
     * @param inputDirection Directional input vector.
     * @param uPressed Unused parameter (reserved for future input).
     */
    public void render(Batch batch, boolean spacePressed, boolean yPressed, Vector2 inputDirection, boolean uPressed) {
        float delta = Gdx.graphics.getDeltaTime();
        stateTime += delta;
        updateHit(delta);

        if (isHealing) {
            healingTimer += delta;
            if (healingTimer >= HEAL_DURATION) {
                isHealing = false;
                healingTimer = 0f;
            }
        }
        // If the player is dead, play the death animation
        if (isDead) {
            currentFrame = deathAnimation.getKeyFrame(stateTime, false);
        } else if (isRolling) {
            currentFrame = rollAnimation.getKeyFrame(stateTime, false);
        } else if (isTurning) {
            turnStateTime += delta;
            currentFrame = turnAnimation.getKeyFrame(turnStateTime, false);
            if (turnAnimation.isAnimationFinished(turnStateTime)) {
                isTurning = false;
                turnStateTime = 0f;
            }
        } else if (isHit) {  // Hit animation branch
            currentFrame = hitAnimation.getKeyFrame(HIT_ANIMATION_DURATION - hitTimer, false);
        } else if (isAttacking && !isRolling) {
            attackTimer += Gdx.graphics.getDeltaTime();
            currentFrame = attackAnimation.getKeyFrame(attackTimer, false);
            if (attackAnimation.isAnimationFinished(attackTimer)) {
                isAttacking = false;
                attackTimer = 0f;
            }
        } else if (isMoving) {
            currentFrame = runAnimation.getKeyFrame(stateTime, true);
        } else {
            currentFrame = idleAnimation.getKeyFrame(stateTime, true);
        }

        // Handle frame flipping
        if ((!facingRight && !currentFrame.isFlipX()) ||
            (facingRight && currentFrame.isFlipX())) {
            currentFrame.flip(true, false);
        }

        batch.draw(currentFrame, position.x, position.y);

        for (int i = healingEffects.size - 1; i >= 0; i--) {
            HealingEffect effect = healingEffects.get(i);
            effect.update(Gdx.graphics.getDeltaTime());
            effect.render(batch);
            if (effect.isFinished()) {
                healingEffects.removeIndex(i);
                effect.dispose();
            }
        }

        batch.setColor(1f, 1f, 1f, 1f);
    }

    public void setPosition(Vector2 position) {
        if (!isDead()) {
            lastAlivePosition.set(position);
        }
        this.position.set(position);
    }


    /**
     * Moves the character in the specified direction if allowed.
     *
     * @param direction Movement vector.
     */
    public void moveTo(Vector2 direction) {
        if (!isRolling && !isDead) {
            if (direction.len() == 0) {
                setIdle(true);
                return;
            }
            AudioManager.getInstance().playWalk();
            if (direction.x < 0 && facingRight) {
                setFacingRight(false);
            } else if (direction.x > 0 && !facingRight) {
                setFacingRight(true);
            }
            isMoving = true;
            position.add(direction);
        }
    }

    /**
     * Applies damage to the player, reducing HP and triggering hit or death animation.
     */
    public void gotDamage() {
        if (!isRolling && !isDead && invulnerabilityTimer == 0f) {
            AudioManager.getInstance().playPlayerGotHit();
            if (healthPoint > 1) {
                healthPoint -= 1;
                // Trigger the hit animation for a full cycle:
                setHit(true);  // using the hit packet logic or dedicated timer method
                stateTime = 0f;
            } else {
                healthPoint = 0;
                setDead(true);  // This resets stateTime and triggers death animation.
                stateTime = 0f;
            }
            invulnerabilityTimer = INVULNERABILITY_DURATION;
        }
    }

    public int getHealthPoint() {
        return healthPoint;
    }

    public int getPotionCount() {
        return potionCount;
    }

    public void setMoving(boolean moving) {
        this.isMoving = moving;
    }

    public void setRolling(boolean rolling) {
        this.isRolling = rolling;
    }

    public void setTurning(boolean turning) {
        this.isTurning = turning;
    }

    public void setDead(boolean dead) {
        if (dead && !this.isDead) {
            this.stateTime = 0f;
        }
        this.isDead = dead;
    }

    public void setHit(boolean hit) {
        if (hit && !this.isHit) {
            this.hitTimer = HIT_ANIMATION_DURATION;
        }
        this.isHit = hit;
    }

    public boolean isAttacking() {
        return isAttacking;
    }

    /**
     * Updates the hit timer and resets hit state when duration ends.
     *
     * @param delta Time passed since last frame.
     */
    public void updateHit(float delta) {
        if (isHit) {
            hitTimer -= delta;
            if (hitTimer <= 0) {
                isHit = false;
                hitTimer = 0;
            }
        }
        if (invulnerabilityTimer > 0f) {
            invulnerabilityTimer -= delta;
            if (invulnerabilityTimer < 0f) {
                invulnerabilityTimer = 0f;
            }
        }
    }

    public void setFacingRight(boolean facingRight) {
        if (this.facingRight != facingRight) {
            this.facingRight = facingRight;
            startTurn();
        }
    }

    public boolean isRolling() {
        return isRolling;
    }

    public boolean isTurning() {
        return isTurning;
    }

    public boolean isHit() {
        return isHit;
    }

    public void setIdle(boolean idle) {
        // Only reset stateTime when we first become idle
        if (idle && !this.isIdle) {
            this.isMoving = false;
            this.isRolling = false;
            // Reset animation timer once on the transition to idle
            this.stateTime = 0f;
        }
        this.isIdle = idle;
    }

    public float getRollAnimationDuration() {
        return rollAnimation.getAnimationDuration();
    }

    public void setStateTime(float time) {
        stateTime = time;
    }

    public void dispose() {
        idleTexture.dispose();
        runTexture.dispose();
        rollTexture.dispose();
        turnTexture.dispose();
        deathTexture.dispose();
        hitTexture.dispose();
    }

    public boolean isMoving() {
        return isMoving;
    }

    public float getStateTime() {
        return stateTime;
    }

    /**
     * Begins a turn animation when facing direction is flipped.
     */
    public void startTurn() {
        if (!isTurning && !isRolling) {
            isTurning = true;
            isAttacking = false;
            turnStateTime = 0f;
        }
    }

    public boolean isIdle() {
        return isIdle;
    }

    public float getTurnStateTime() {
        return turnStateTime;
    }

    public boolean isTurnAnimationActive() {
        // The turning animation is active if we are turning and turnStateTime is less than the full duration.
        return isTurning && (turnStateTime < turnAnimation.getAnimationDuration());
    }

    public float getTurnAnimationDuration() {
        return turnAnimation.getAnimationDuration();
    }

    public boolean canAttack() {
        return !isDead && !isRolling && !isTurning && !isHit && !isAttacking;
    }

    public boolean isDeathAnimationFinished() {
        return isDead && deathAnimation.isAnimationFinished(stateTime);
    }

    public void respawnAt(Vector2 pos) {
        setDead(false);
        healthPoint = 5;
        potionCount = 5;
        isHit = false;
        isRolling = false;
        isAttacking = false;
        stateTime = 0f;
        turnStateTime = 0f;
        this.position.set(lastAlivePosition);
    }

    public Vector2 getLastAlivePosition() {
        return lastAlivePosition.cpy();
    }

    public void setLastAlivePosition(Vector2 lastAlivePosition) {
        this.lastAlivePosition.set(lastAlivePosition);
    }

    /**
     * Get hitbox for the player
     * @return Hitbox of the player character
     */
    public Rectangle getHitbox() {
        if (!isFacingRight()) {
            return new Rectangle(position.x + 55, position.y, 25, 40);
        } else
            return new Rectangle(position.x + 45, position.y, 25, 40);
    }
}
