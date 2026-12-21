package ee.taltech.iti0301.game.npclogic;

import com.badlogic.gdx.math.Vector2;
import ee.taltech.iti0301.game.Network;
import ee.taltech.iti0301.game.screens.GameScreen;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class FinalBossLogic {


    public enum State { IDLE, WANDERING, FIREBALL_ATTACKING, SHOCKWAVE_ATTACKING, RETURNING, DYING, HURT }

    public State currentState;
    public float stateTime;
    protected Vector2 position;
    protected GameScreen gameScreen;

    protected float attackRange = 192f;
    protected float speed = 50f;

    protected float stateDuration = 0f;
    protected Vector2 wanderDirection;
    public boolean facingRight = true;
    protected Vector2 anchorPosition;
    private final float leashRadius = 600f;
    private final float leashRecoveryRadius = 300f;
    private float leashGraceTimer = 0f;
    private static final float LEASH_GRACE_DURATION = 2.0f;

    private final List<Vector2[]> pendingFireballs = new ArrayList<>();
    private boolean hasFired = false;
    private boolean hasShockwaved = false;
    private Vector2 shockwaveCenter = null;

    private int healthPoint = 100;
    private boolean isDead = false;
    private float hurtTimer = 0f;
    private static final float HURT_DURATION = 1.0f;

    private float respawnTimer = 0f;
    private static final float RESPAWN_DELAY = 60.0f;

    public float currentAttackDuration = 0f;

    public float currentWidth = 0f;
    public float currentHeight = 0f;

    private State nextStateAfterHurt = State.IDLE;
    private float attackCooldown = 0f;

    public FinalBossLogic(float x, float y) {
        position = new Vector2(x, y);
        anchorPosition = new Vector2(x, y);
        currentState = State.IDLE;
        stateTime = 0f;
        stateDuration = 0f;
        wanderDirection = new Vector2(1, 0);
    }

    public boolean hasFired() {
        return hasFired;
    }

    public boolean hasShockwaved() {
        return hasShockwaved;
    }

    public Vector2 getShockwaveCenter() {
        return shockwaveCenter;
    }

    public Vector2 getPosition() {
        return position;
    }

    public boolean isFacingRight() {
        return facingRight;
    }

    public void update(float delta, Collection<Network.PlayerUpdatePacket> playerPackets) {
        if (isDead) {
            respawnTimer += delta;
            if (respawnTimer >= RESPAWN_DELAY) {
                respawn();
            }
            return;
        }

        // HURT state
        if (currentState == State.HURT) {
            hurtTimer -= delta;
            Vector2 closest = findClosestPlayer(playerPackets);
            if (closest != null) {
                float dragonCenterX = position.x + currentWidth / 2f;
                facingRight = closest.x >= dragonCenterX;
            }
            if (hurtTimer <= 0) {
                currentState = nextStateAfterHurt;
                stateTime = 0f;
                stateDuration = 0f;
                hasFired = false;
                hasShockwaved = false;
            }
        }

        // RETURNING state
        leashGraceTimer -= delta;
        float distFromAnchor = getCenter().dst(anchorPosition);

        // Apply leash unless we're inside a grace period
        if (distFromAnchor > leashRadius && leashGraceTimer <= 0f) {
            if (currentState != State.RETURNING) {
                currentState = State.RETURNING;
                stateTime = 0f;
                stateDuration = 0f;
                hasFired = false;
                hasShockwaved = false;
            }
            updateReturning(delta);
            return;
        }

        // If in RETURNING and now within recovery zone → allow attacks
        if (currentState == State.RETURNING && distFromAnchor <= leashRecoveryRadius) {
            currentState = State.IDLE; // or a smarter state
            stateTime = 0f;
            stateDuration = 0f;
        }


        // Only update facing if not attacking
        if (currentState != State.FIREBALL_ATTACKING && currentState != State.SHOCKWAVE_ATTACKING) {
            Vector2 closest = findClosestPlayer(playerPackets);
            if (closest != null) {
                float dragonCenterX = position.x + 512f / 2f;
                facingRight = closest.x >= dragonCenterX;
            }
        }

        stateTime += delta;
        attackCooldown -= delta;
        stateDuration += delta;

        switch (currentState) {
            case IDLE:
                updateIdle(delta, playerPackets);
                break;
            case WANDERING:
                updateWandering(delta);
                break;
            case FIREBALL_ATTACKING:
                updateFireballAttack(delta, playerPackets);
                break;
            case SHOCKWAVE_ATTACKING:
                updateShockwaveAttack(delta, playerPackets);
                break;
            case RETURNING:
                updateReturning(delta);
                break;
            case DYING:
                break;
        }

        if (currentState != State.DYING && currentState != State.FIREBALL_ATTACKING
            && currentState != State.SHOCKWAVE_ATTACKING && currentState != State.HURT) {
            checkForAttackTrigger(playerPackets);
        }
    }

    private void updateReturning(float delta) {
        Vector2 toAnchor = new Vector2(anchorPosition).sub(position);
        if (toAnchor.len() < 10f) {
            currentState = State.IDLE;
            stateTime = 0f;
            stateDuration = 0f;
            return;
        }

        Vector2 moveVec = toAnchor.nor().scl(speed * delta);
        moveVec.limit(300f * delta); // safe clamp
        position.add(moveVec);
        facingRight = moveVec.x >= 0;
    }

    private void updateFireballAttack(float delta, Collection<Network.PlayerUpdatePacket> playerPackets) {
        if (isDead) return;
        if (hasFired) return;

        Vector2 targetPos = getClosestPlayerPosition(playerPackets);
        if (targetPos == null || getCenter().dst(targetPos) > attackRange * 2f) {
            currentState = State.RETURNING;
            stateTime = 0f;
            stateDuration = 0f;
            return;
        }

        float dragonCenterX = position.x + currentWidth / 2f;
        facingRight = targetPos.x >= dragonCenterX - 64f;

        float distance = targetPos.dst(getCenter());
        if (distance > 50f) {
            Vector2 moveVec = new Vector2(targetPos).sub(position);
            if (moveVec.len() > 1e-3f) {
                float maxSpeed = 300f;
                if (moveVec.len() > maxSpeed) {
                    moveVec.setLength(maxSpeed);
                }
                moveVec.scl(delta);
                position.add(moveVec);
            }
        }

        if (stateTime >= 1.2f) {
            hasFired = true;
            spawnFireballAt(targetPos);
        }
    }

    private void updateShockwaveAttack(float delta, Collection<Network.PlayerUpdatePacket> playerPackets) {
        if (isDead) return;
        if (!hasShockwaved) {
            Vector2 targetPos = getClosestPlayerPosition(playerPackets);
            if (targetPos == null || getCenter().dst(targetPos) > attackRange * 2f) {
                currentState = State.RETURNING;
                stateTime = 0f;
                stateDuration = 0f;
                return;
            }

            float dragonCenterX = position.x + currentWidth / 2f;
            facingRight = targetPos.x <= dragonCenterX - 64f;
            float distance = targetPos.dst(getCenter());
            if (distance > 50f) {
                Vector2 moveVec = new Vector2(targetPos).sub(position);
                if (moveVec.len() > 1e-3f) {
                    float maxSpeed = 300f;
                    if (moveVec.len() > maxSpeed) {
                        moveVec.setLength(maxSpeed);
                    }
                    moveVec.scl(delta);
                    position.add(moveVec);
                }
            }
            if (stateTime >= 1.2f) {
                hasShockwaved = true;
                float offsetX = facingRight ? -64f : 64f;
                float centerX = position.x + currentWidth / 2f;
                float centerY = position.y + 128f;
                shockwaveCenter = new Vector2(centerX + offsetX, centerY);
            }
        }
    }

    public void notifyFireballHandled() {
        hasFired = false;
        transitionToIdle();
    }

    public void notifyShockwaveHandled() {
        hasShockwaved = false;

        // Immediately switch to another state (e.g., fireball attack or idle)
        if (Math.random() < 0.5f) {
            currentState = State.FIREBALL_ATTACKING;
            hasFired = false;
            currentAttackDuration = 1.2f;
        } else {
            currentState = State.IDLE;
        }

        stateTime = 0f;
        stateDuration = 0f;
    }

    private void spawnFireballAt(Vector2 target) {
        float range = 400f;
        float spriteWidth = 512f;
        float spriteHeight = 314f;
        float correctionOffset = 320f;
        float mouthOffsetX = 166f;
        float mouthOffsetY = 50f;

        float baseX = position.x + spriteWidth / 2f - correctionOffset;
        float mouthX = baseX + (facingRight ? mouthOffsetX : -mouthOffsetX + 32f);
        float mouthY = position.y + spriteHeight / 2f + mouthOffsetY;

        Vector2 startPos = new Vector2(mouthX, mouthY);
        Vector2 baseDir = new Vector2(target).sub(startPos).nor();

        float[] angles = {-40f, -20f, 0f, 20f, 40f};
        for (float angle : angles) {
            Vector2 dir = new Vector2(baseDir).rotateDeg(angle);
            spawnSingleFireball(startPos, dir, range);
        }
    }

    private void spawnSingleFireball(Vector2 startPos, Vector2 direction, float range) {
        Vector2 endPos = new Vector2(startPos).add(direction.scl(range));
        pendingFireballs.add(new Vector2[]{startPos, endPos});
    }

    private Vector2 findClosestPlayer(Collection<Network.PlayerUpdatePacket> packets) {
        Vector2 closest = null;
        float minDistance = Float.MAX_VALUE;
        Vector2 bossCenter = getCenter();

        for (Network.PlayerUpdatePacket p : packets) {
            if (p.isDead) continue;
            Vector2 playerCenter = new Vector2(p.x, p.y);

            float dist = playerCenter.dst(bossCenter);
            if (dist < minDistance) {
                minDistance = dist;
                closest = playerCenter;
            }
        }
        return closest;
    }

    private Vector2 getClosestPlayerPosition(Collection<Network.PlayerUpdatePacket> packets) {
        Vector2 closest = null;
        float minDistance = Float.MAX_VALUE;
        Vector2 bossCenter = getCenter(); // use boss center

        for (Network.PlayerUpdatePacket p : packets) {
            if (p.isDead) continue;
            Vector2 playerCenter = new Vector2(p.x, p.y);

            float dist = bossCenter.dst(playerCenter);
            if (dist < minDistance) {
                minDistance = dist;
                closest = playerCenter;
            }
        }
        return closest;
    }


    private void updateIdle(float delta, Collection<Network.PlayerUpdatePacket> playerPositions) {
        Vector2 closest = findClosestPlayer(playerPositions);
        if (stateDuration > 3f && closest != null && getCenter().dst(closest) < 320f) {
            currentState = State.WANDERING;
            stateDuration = 0f;
            wanderDirection.set((float) Math.random() * 2 - 1f, (float) Math.random() * 2 - 1f).nor();
        }
    }

    private void updateWandering(float delta) {
        Vector2 toAnchor = new Vector2(anchorPosition).sub(position);
        Vector2 movement = new Vector2(wanderDirection).scl(speed * delta);
        if (toAnchor.len() > 500f) {
            wanderDirection.lerp(toAnchor.nor(), 0.05f);
            wanderDirection.nor();
        }
        position.add(movement);
        facingRight = wanderDirection.x > 0;
        if (stateDuration > 5f) {
            currentState = State.IDLE;
            stateDuration = 0f;
        }
    }

    private void checkForAttackTrigger(Collection<Network.PlayerUpdatePacket> playerPackets) {
        if (currentState == State.RETURNING) return;
        if (attackCooldown > 0f) return;

        Vector2 bossCenter = getCenter();

        for (Network.PlayerUpdatePacket p : playerPackets) {
            if (p.isDead) continue;

            Vector2 playerCenter = new Vector2(p.x + 16f, p.y + 16f);
            float distance = bossCenter.dst(playerCenter);

            if (distance < 1000f) {
                if (Math.random() < 0.5f) {
                    currentState = State.FIREBALL_ATTACKING;
                    hasFired = false;
                    currentAttackDuration = 1.2f;
                } else {
                    currentState = State.SHOCKWAVE_ATTACKING;
                    hasShockwaved = false;
                    shockwaveCenter = null;
                    currentAttackDuration = 1.4f;
                }
                attackCooldown = 2.0f;
                stateDuration = 0f;
                stateTime = 0f;

                break;
            }
        }
    }

    private void transitionToIdle() {
        currentState = State.IDLE;
        stateTime = 0f;
        stateDuration = 0f;
    }

    public List<Vector2[]> getPendingFireballs() {
        return pendingFireballs;
    }

    public void clearPendingFireballs() {
        pendingFireballs.clear();
    }

    private void respawn() {
        healthPoint = getMaxHealth();
        isDead = false;
        currentState = State.IDLE;
        stateTime = 0f;
        stateDuration = 0f;
        respawnTimer = 0f;
        position.set(anchorPosition);
    }

    public void takeDamage() {
        if (isDead) return;

        leashGraceTimer = LEASH_GRACE_DURATION;

        if (--healthPoint <= 0) {
            isDead = true;
            currentState = State.DYING;
            stateTime = 0f;
        } else {
            if (currentState == State.HURT) {
                // Don't reset hurtTimer — already hurt and processing it
                return;
            }

            if (currentState != State.FIREBALL_ATTACKING && currentState != State.SHOCKWAVE_ATTACKING) {
                currentState = State.HURT;
                stateTime = 0f;
                hurtTimer = HURT_DURATION;
                nextStateAfterHurt = determineNextStateAfterHurt();
            }
        }
    }

    private State determineNextStateAfterHurt() {
        State attackState;
        if (Math.random() < 0.5) {
            hasFired = false;
            currentAttackDuration = 1.2f;
            attackState = State.FIREBALL_ATTACKING;
        } else {
            hasShockwaved = false;
            shockwaveCenter = null;
            currentAttackDuration = 1.4f;
            attackState = State.SHOCKWAVE_ATTACKING;
        }
        return attackState;
    }

    public State getState() {
        return currentState;
    }

    public float getStateTime() {
        return stateTime;
    }

    public boolean isDead() {
        return isDead;
    }

    public void setGameScreen(GameScreen screen) {
        this.gameScreen = screen;
    }

    public void setVisualSize(float width, float height) {
        this.currentWidth = width;
        this.currentHeight = height;
    }

    public int getHealthPoint() {
        return healthPoint;
    }

    public int getMaxHealth() {
        return 100;
    }

    public Vector2 getCenter() {
        return new Vector2(position.x + currentWidth / 2f, position.y + currentHeight / 2f);
    }
}
