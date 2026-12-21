package ee.taltech.iti0301.game;

import ee.taltech.iti0301.game.npclogic.BigDragonLogic;
import ee.taltech.iti0301.game.npclogic.SmallDragonLogic;
import ee.taltech.iti0301.game.npclogic.FinalBossLogic;

/**
 * This class contains all network packet definitions used for communication
 * between the server and clients in the multiplayer game.
 */
public class Network {

    /**
     * Packet containing full state information about a player.
     * Sent frequently to synchronize player positions and actions.
     */
    public static class PlayerUpdatePacket {
        public int playerId;
        public float x, y;
        public boolean isRolling;
        public boolean isTurning;
        public boolean isHit;
        public boolean isDead;
        public boolean isMoving;
        public float stateTime;       // overall animation timer for idle/run/roll
        public float turnStateTime;   // NEW: timer specifically for turning animation
        public boolean facingRight;
        public boolean forceTurning;
        public boolean isAttacking;
        public int attackId = -1;
        public float attackStartTime = 0f;
        public float attackEndTime = 0f;

        public PlayerUpdatePacket() {}
    }

    public static class DisconnectPacket {
        public int playerId;
        public DisconnectPacket() {}
    }

    public static class HitPacket {
        public int playerId;
        // It is for future development.
        public HitPacket() {}
    }

    /**
     * Packet used to send movement-related information for a player.
     */
    public static class MovePacket {
        public int playerId;
        public float x, y;
        public boolean isRolling;
        public boolean isTurning;
        public boolean isDead;
        public boolean isHit;
        public boolean isMoving;

        public MovePacket() {}
    }

    /**
     * Packet used to send action states such as rolling, turning, or being hit.
     */
    public static class ActionPacket {
        public int playerId;
        public boolean isRolling;
        public boolean isTurning;
        public boolean isHit;
        public boolean isAttacking;

        public ActionPacket() {}
    }

    /**
     * Packet containing state updates for the small dragon entity in the game.
     */
    public static class SmallDragonUpdatePacket {
        public int enemyId;
        public float x;
        public float y;
        public SmallDragonLogic.State state;
        public boolean facingRight;
        public float stateTime;
        public int health;
        public int maxHealth;
    }

    /**
     * Packet containing state updates for the big dragon entity in the game.
     */
    public static class BigDragonUpdatePacket {
        public int enemyId;
        public float x;
        public float y;
        public BigDragonLogic.State state;
        public boolean facingRight;
        public float stateTime;
        public int health;
        public int maxHealth;
    }

    /**
     * Packet representing a fireball attack from the dragon.
     */
    public static class FireballPacket {
        public float startX, startY;
        public float endX, endY;
        public long spawnTime;
        public int dragonId;
        public int finalBossId;
        public FireballPacket() {}
    }
    public static class FinalBossDamagePacket {
        public int finalBossId;
        public int damageAmount;
    }

    /**
     * Packet representing a ring of fire attack from the big dragon
     */
    public static class FireRingPacket {
        public float startX, startY;
        public float endX, endY;
        public long spawnTime;
        public int dragonId;
        public FireRingPacket() {}
    }

    /**
     * Packet representing a Shockwave attack from FinalBoss.
     */
    public static class ShockwavePacket {
        public float x, y;
        public long spawnTime;
        public int finalBossId;
        public float maxRadius;
        public float duration;
    }

    /**
     * Packet dealing damage to small dragon
     */
    public static class DragonDamagePacket {
        public int dragonId;
        public int damageAmount;
    }

    /**
     * Packet dealing damage to big dragon
     */
    public static class BigDragonDamagePacket {
        public int dragonId;
        public int damageAmount;
    }

    /**
     * Packet dealing damage to player
     */
    public static class PlayerDamagePacket {
        public int playerId;
        public int damageAmount;
    }

    /**
     * Packet containing state updates for the small dragon entity in the game.
     */
    public static class FinalBossUpdatePacket {
        public float x;
        public float y;
        public FinalBossLogic.State state;
        public boolean facingRight;
        public float stateTime;
        public int health;
        public int maxHealth;
    }

    public static class QuestUpdatePacket {
        public int playerId;
        public String questId;
        public int progressAmount;

        public QuestUpdatePacket() {}
    }

}
