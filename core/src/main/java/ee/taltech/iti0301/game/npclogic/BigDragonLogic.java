package ee.taltech.iti0301.game.npclogic;

import com.badlogic.gdx.math.Vector2;
import ee.taltech.iti0301.game.Network;
import ee.taltech.iti0301.game.screens.GameScreen;

import java.util.Collection;

public class BigDragonLogic {

    public enum State { IDLE, WANDERING, ATTACKING, DYING, HURT }

    public State currentState;
    public float stateTime;
    protected Vector2 position;
    protected GameScreen gameScreen;

    protected float attackRange = 200f;
    protected float speed = 50f;

    protected float stateDuration = 0f;
    protected Vector2 wanderDirection;
    public boolean facingRight = true;
    protected Vector2 anchorPosition;

    private boolean hasFired = false;
    private Vector2 fireStartPos = new Vector2();
    private Vector2 fireEndPos = new Vector2();
    private float fireCooldown = 0f;

    private int maxHealth = 10;
    private int healthPoint = 10;
    private boolean isDead = false;
    private float hurtTimer = 0f;
    private static final float HURT_DURATION = 1.0f;

    private float respawnTimer = 0f;
    private static final float RESPAWN_DELAY = 5.0f;

    private float invulnerableTimer = 0f;
    private static final float INVULNERABLE_DURATION = 1.5f;

    private Runnable onDeathCallback;
    private boolean deathTriggered = false;

    /**
     * Constructor initializing the dragon's position and default state.
     */
    public BigDragonLogic(float x, float y) {
        position = new Vector2(x, y);
        anchorPosition = new Vector2(x, y); // Starting point as anchor
        currentState = State.IDLE;
        stateTime = 0f;
        stateDuration = 0f;
        wanderDirection = new Vector2(1, 0); // Default wander direction
    }

    public void setOnDeath(Runnable callback) {
        this.onDeathCallback = callback;
    }

    public boolean hasFired() {
        return hasFired;
    }

    public Vector2 getFireStartPos() {
        return fireStartPos;
    }

    public Vector2 getFireEndPos() {
        return fireEndPos;
    }

    public void resetFireFlag() {
        hasFired = false;
    }

    /**
     * Links the dragon logic with the game screen for spawning visual effects (e.g. fireballs).
     *@param screen The game screen instance that manages visual entities.
     */
    public void setGameScreen(GameScreen screen) {
        this.gameScreen = screen;
    }

    public Vector2 getPosition() {
        return position;
    }

    public State getState() {
        return currentState;
    }

    public boolean isDead() {return isDead;}

    public float getStateTime() {
        return stateTime;
    }

    /** Main update loop called every frame. Handles AI state transitions and behavior.
     * @param delta Time since last frame
     * @param playerPackets .
     */
    public void update(float delta, Collection<Network.PlayerUpdatePacket> playerPackets) {

        if (invulnerableTimer > 0f) invulnerableTimer -= delta;

        //If the dragon is dead, increment the respawn timer and check for respawn.
        if (isDead) {
            respawnTimer += delta;
            if (respawnTimer >= RESPAWN_DELAY) {
                respawn();
            }
            return;
        } else if (currentState == State.HURT) {
            hurtTimer -= delta;
            if (hurtTimer <= 0) {
                currentState = State.IDLE;
                stateTime = 0f;
            }
            return;
        }

        stateTime += delta;
        stateDuration += delta;

        switch (currentState) {
            case IDLE:
                updateIdle(delta, playerPackets);
                break;
            case WANDERING:
                updateWandering(delta);
                break;
            case ATTACKING:
                updateAttacking(delta, playerPackets);
                break;
            case DYING:
                break;
        }

        if (currentState != State.DYING && currentState != State.ATTACKING) {
            checkForAttackTrigger(playerPackets);
        }
    }
    /**
     * Handles logic while dragon is idle. Transitions to wandering after timeout.
     * @param delta Time since last frame (in seconds).
     */
    private void updateIdle(float delta, Collection<Network.PlayerUpdatePacket> playerPositions) {
        if (isDead) return;
        final float IDLE_DISTANCE = 1000f;
        Vector2 closestPlayer = findClosestPlayer(playerPositions);
        if (closestPlayer == null) return;
        if (stateDuration > 3f && closestPlayer.dst(position) < IDLE_DISTANCE) {
            currentState = State.WANDERING;
            stateDuration = 0f;
            wanderDirection.set((float) Math.random() * 2 - 1f, (float) Math.random() * 2 - 1f).nor();
        }
    }
    /**
     * Moves the dragon in a random direction. Transitions back to idle after timeout.
     * @param delta Time since last frame (in seconds).
     */
    private void updateWandering(float delta) {
        if (isDead) return;

        final float MAX_DISTANCE_FROM_ANCHOR = 500f;

        Vector2 toAnchor = new Vector2(anchorPosition).sub(position);
        float distanceFromAnchor = toAnchor.len();

        if (distanceFromAnchor > MAX_DISTANCE_FROM_ANCHOR) {
            Vector2 anchorDirection = toAnchor.nor();
            wanderDirection.lerp(anchorDirection, 0.05f);
            wanderDirection.nor();
        }

        position.add(wanderDirection.x * speed * delta, wanderDirection.y * speed * delta);

        facingRight = wanderDirection.x >= 0;

        if (stateDuration > 5f) {
            currentState = State.IDLE;
            stateDuration = 0f;
        }

    }
    /**
     * Handles target tracking, movement toward player, and fireball attacks while in ATTACKING state.
     * @param delta Time since last frame (in seconds).
     * @param playerPackets .
     */
    private void updateAttacking(float delta, Collection<Network.PlayerUpdatePacket> playerPackets) {
        if (isDead) return;

        // Find the closest alive target
        float minDistance = Float.MAX_VALUE;
        Network.PlayerUpdatePacket currentTarget = null;
        for (Network.PlayerUpdatePacket p : playerPackets) {
            // Skip dead players
            if (p.isDead) continue;
            Vector2 playerPos = new Vector2(p.x - 64, p.y - 64);
            float dist = playerPos.dst(position);
            if (dist < minDistance) {
                minDistance = dist;
                currentTarget = p;
            }
        }

        // If no valid target was found, revert to IDLE.
        if (currentTarget == null) {
            currentState = State.IDLE;
            stateDuration = 0f;
            return;
        }

        // Check if the current target has become dead
        if (currentTarget.isDead) {
            currentState = State.IDLE;
            stateDuration = 0f;
            return;
        }

        // Use the currentTarget's position for attack logic.
        Vector2 targetPos = new Vector2(currentTarget.x - 64, currentTarget.y - 64);
        float distance = targetPos.dst(position);

        final float MAX_ATTACK_RANGE = attackRange * 2.0f;
        if (distance > MAX_ATTACK_RANGE) {
            currentState = State.IDLE;
            stateDuration = 0f;
            return;
        }

        // If too far, move closer
        final float STOP_DISTANCE = 50f;
        Vector2 direction = new Vector2(targetPos).sub(position).nor();
        facingRight = direction.x >= 0;
        if (distance > STOP_DISTANCE) {
            position.add(direction.x * speed * delta, direction.y * speed * delta);
        }

        // Firing logic: if within range, accumulate cooldown then fire
        fireCooldown += delta;
        if (fireCooldown >= 0.9f) {
            fireCooldown = 0f;
            hasFired = true;
            spawnFireballAt(targetPos);
            spawnFireRingAt(targetPos);
        }
    }

    /** Finds and returns the closest player to the dragon.
     * @param playerPackets Array of player positions
     * @return Position of closest player, or null if none
     */
    private Vector2 findClosestPlayer(Collection<Network.PlayerUpdatePacket> playerPackets) {
        Vector2 closest = null;
        float minDistance = Float.MAX_VALUE;
        for (Network.PlayerUpdatePacket p : playerPackets) {
            if (p.isDead) continue;  // skip dead players
            Vector2 playerPos = new Vector2(p.x, p.y);
            float dist = playerPos.dst(position);
            if (dist < minDistance) {
                minDistance = dist;
                closest = playerPos;
            }
        }
        return closest;
    }


    /** Deals damage to AI and stuns it for 1 second.
     *  If health reaches 0 AI dies.
     */
    public void takeDamage() {
        if (isDead || invulnerableTimer > 0f) return;
        if (healthPoint > 1) {
            healthPoint -= 1;
            currentState = State.HURT;
            stateTime = 0f;
            hurtTimer = HURT_DURATION;
            invulnerableTimer = INVULNERABLE_DURATION;
        } else {
            healthPoint -= 1;
            isDead = true;
            currentState = State.DYING;
            stateTime = 0f;
            if (!deathTriggered) {
                deathTriggered = true;
                if (onDeathCallback != null) {
                    onDeathCallback.run();
                }
            }
        }
    }

    /**
     * Calculates fireball trajectory based on target and triggers visual spawn.
     * @param target The position of the target player.
     */
    private void spawnFireballAt(Vector2 target) {
        Vector2 direction = new Vector2(target).sub(position).nor();
        float range = 200f;

        Vector2 startPos = new Vector2(position).add(new Vector2(direction).scl(0));
        Vector2 endPos = new Vector2(startPos).add(new Vector2(direction).scl(range));

        fireStartPos.set(startPos);
        fireEndPos.set(endPos);

        if (gameScreen != null) {
            gameScreen.spawnFireball(startPos, endPos);
        }
    }

    /**
     * Calculates firering trajectory based on target and triiggers visual spawn.
     * @param target The position of the target player.
     */
    private void spawnFireRingAt(Vector2 target) {
        Vector2 direction = new Vector2(target).sub(position).nor();
        float offsetDistance = 20f;
        float range = 300f;

        Vector2 startPos = new Vector2(position).add(new Vector2(direction).scl(offsetDistance));
        Vector2 endPos = new Vector2(startPos).add(new Vector2(direction).scl(range));

        fireStartPos.set(startPos);
        fireEndPos.set(endPos);

        if (gameScreen != null) {
            gameScreen.spawnRingOfFire(startPos, endPos);
        }

    }

    /**
     * Checks if any players are within attack range to trigger ATTACKING state.
     * @param playerPackets Array of player positions to evaluate.
     */
    private void checkForAttackTrigger(Collection<Network.PlayerUpdatePacket> playerPackets) {
        for (Network.PlayerUpdatePacket p : playerPackets) {
            if (p.isDead) continue;  // Skip dead players
            Vector2 playerPos = new Vector2(p.x, p.y);
            if (playerPos.dst(position) < attackRange) {
                currentState = State.ATTACKING;
                stateDuration = 0f;
                stateTime = 0f;
                break;
            }
        }
    }

    /**
     * Method allows dragon to respawn after being killed
     */
    private void respawn() {
        healthPoint = maxHealth;
        isDead = false;
        deathTriggered = false;
        currentState = State.IDLE;

        stateTime = 0f;
        stateDuration = 0f;
        respawnTimer = 0f;

        position.set(anchorPosition);
    }

    /**
     * Get max health of bigdragon
     * @return Max health for big dragon
     */
    public int getMaxHealth() {
        return maxHealth;
    }

    public float getInvulnerableTimer() {
        return invulnerableTimer;
    }

    /**
     * Get current healthpoints of bigdragon.
     * @return current HP of bigdragon.
     */
    public int getHealthPoint() {
        return healthPoint;
    }
}
