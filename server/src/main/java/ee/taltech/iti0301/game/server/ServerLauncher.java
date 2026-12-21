package ee.taltech.iti0301.game.server;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Listener;
import com.esotericsoftware.kryonet.Server;
import ee.taltech.iti0301.game.Network;
import ee.taltech.iti0301.game.npclogic.FinalBossLogic;
import ee.taltech.iti0301.game.npclogic.BigDragonLogic;
import ee.taltech.iti0301.game.npclogic.SmallDragonLogic;
import ee.taltech.iti0301.game.projectile.FinalBossFireball;
import ee.taltech.iti0301.game.projectile.Fireball;
import ee.taltech.iti0301.game.projectile.RingOfFire;
import ee.taltech.iti0301.game.projectile.FinalBossShockwave;
import ee.taltech.iti0301.game.quests.KillEnemyQuestTrigger;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ServerLauncher {

    private static final Logger logger = Logger.getLogger(ServerLauncher.class.getName());

    private static final int TCP_PORT = 8081;
    private static final int UDP_PORT = 8082;
    private Server server;
    private HashMap<Integer, Network.PlayerUpdatePacket> players = new HashMap<>();
    private HashMap<Integer, SmallDragonLogic> dragons = new HashMap<>();
    private HashMap<Integer, FinalBossLogic> finalBossDragons = new HashMap<>();
    private HashMap<Integer, BigDragonLogic> bigDragons = new HashMap<>();
    private final HashMap<Integer, Integer> lastProcessedAttack = new HashMap<>();
    private final Set<Integer> deadBigDragons = new HashSet<>();
    private final Set<Integer> deadFinalBosses = new HashSet<>();

    private ArrayList<Fireball> fireballs = new ArrayList<>();
    private ArrayList<RingOfFire> fireRings = new ArrayList<>();
    private ArrayList<FinalBossFireball> finalBossFireballs = new ArrayList<>();
    private ArrayList<FinalBossShockwave> finalBossShockwaves = new ArrayList<>();
    private static final float MELEE_RANGE = 100f;
    private static final float MELEE_HALF_ANGLE = (float)Math.toRadians(45);
    private List<Vector2> smallDragonSpawns;
    private List<Vector2> bigDragonSpawns;
    private boolean shockwaveSpawned = false;

    public static void main(String[] args) {
        new ServerLauncher().startServer();
    }

    /**
     * Put the server to work.
     * Initializes and starts the game server using Kryonet networking library.
     * - Registers all necessary packet classes for serialization.
     * - Binds the server to specified TCP and UDP ports.
     * - Spawns a game loop in a separate thread that:
     *     - Updates the small dragon's logic and state.
     *     - Broadcasts the dragon's position and state to all clients.
     *     - Handles dragon fireball spawning and broadcasting.
     * - Listens for incoming client connections, disconnections, and data packets.
     *     - On connection: sends all existing player states to the new client and broadcasts the new player.
     *     - On disconnection: removes the player and notifies all other clients.
     *     - On receiving player or hit updates: relays this data to all connected clients.
     */
    public void startServer() {
        server = new Server();
        server.start();

        smallDragonSpawns = new ArrayList<>();
        smallDragonSpawns.addAll(generateRandomSpawns( 10, 8500, 8900, 3000, 3450)); // north small
        smallDragonSpawns.addAll(generateRandomSpawns(10, 12300, 12700, 5000, 5500)); // NW small
        smallDragonSpawns.addAll(generateRandomSpawns( 10, 1750, 2250, 4750, 5250)); // NE small
        smallDragonSpawns.addAll(generateRandomSpawns(20, 1500, 2500, 11000, 13000)); // NW large
        smallDragonSpawns.addAll(generateRandomSpawns(30, 11000, 14000, 8000, 10000)); // NE large
        smallDragonSpawns.addAll(generateRandomSpawns(1, 8124, 8125, 5348, 5349)); // for quest test.

        bigDragonSpawns = new ArrayList<>();
        bigDragonSpawns.addAll(generateRandomSpawns( 1, 8500, 8900, 3000, 3450)); // north small
        bigDragonSpawns.addAll(generateRandomSpawns(2, 12300, 12700, 5000, 5500)); // NW small
        bigDragonSpawns.addAll(generateRandomSpawns( 2, 1750, 2250, 4750, 5250)); // NE small
        bigDragonSpawns.addAll(generateRandomSpawns(10, 1500, 2500, 11000, 13000)); // NW large
        bigDragonSpawns.addAll(generateRandomSpawns(15, 11000, 14000, 8000, 10000)); // NE large
        bigDragonSpawns.addAll(generateRandomSpawns(1, 8124, 8125, 5348, 5349)); // for quest test.

        try {
            server.getKryo().register(Network.HitPacket.class);
            server.getKryo().register(Network.DisconnectPacket.class);
            server.getKryo().register(Network.MovePacket.class);
            server.getKryo().register(Network.ActionPacket.class);
            server.getKryo().register(Network.SmallDragonUpdatePacket.class);
            server.getKryo().register(Network.FinalBossUpdatePacket.class);
            server.getKryo().register(SmallDragonLogic.State.class);
            server.getKryo().register(FinalBossLogic.State.class);
            server.getKryo().register(Network.PlayerUpdatePacket.class);
            server.getKryo().register(java.util.HashMap.class);
            server.getKryo().register(java.util.ArrayList.class);
            server.getKryo().register(Vector2.class);
            server.getKryo().register(Network.FireballPacket.class);
            server.getKryo().register(Network.DragonDamagePacket.class);
            server.getKryo().register(Network.FinalBossDamagePacket.class);
            server.getKryo().register(Network.PlayerDamagePacket.class);
            server.getKryo().register(Network.BigDragonUpdatePacket.class);
            server.getKryo().register(BigDragonLogic.State.class);
            server.getKryo().register(Network.BigDragonDamagePacket.class);
            server.getKryo().register(Network.FireRingPacket.class);
            server.getKryo().register(Network.QuestUpdatePacket.class);
            server.getKryo().register(Network.ShockwavePacket.class);
            server.getKryo().register(FinalBossLogic.State.class);

            server.bind(TCP_PORT, UDP_PORT);
            logger.info("Server is running...");

            KillEnemyQuestTrigger smallDragonQuestTrigger = new KillEnemyQuestTrigger(server, players, "KillSmallDragon", 300f);
            KillEnemyQuestTrigger bigDragonQuestTrigger = new KillEnemyQuestTrigger(server, players, "KillBigDragon", 300f);
            KillEnemyQuestTrigger finalBossQuestTrigger = new KillEnemyQuestTrigger(server, players, "KillFinalBoss", 500f);


            // Initialize finalBoss
            int newFinalBossId = finalBossDragons.size() + 1;
            FinalBossLogic finalBoss = new FinalBossLogic(7100, 12150);
            finalBossDragons.put(newFinalBossId, finalBoss);

            int nextId = 1;
            for (Vector2 spawn : smallDragonSpawns) {
                SmallDragonLogic d = new SmallDragonLogic(spawn.x, spawn.y);
                dragons.put(nextId, d);
                nextId++;

                d.setOnDeath(() -> {
                    for (Network.PlayerUpdatePacket player : players.values()) {
                        float distance = new Vector2(player.x, player.y).dst(d.getPosition());

                        if (distance < 300 && !player.isDead) {
                            Network.QuestUpdatePacket packet = new Network.QuestUpdatePacket();
                            packet.playerId = player.playerId;
                            packet.questId = "KillSmallDragon";
                            packet.progressAmount = 1;

                            server.sendToTCP(player.playerId, packet);
                        }
                    }
                });
            }

            for (Vector2 spawn : bigDragonSpawns) {
                BigDragonLogic d = new BigDragonLogic(spawn.x, spawn.y);
                bigDragons.put(nextId, d);

                int currentId = nextId;

                d.setOnDeath(() -> {
                    for (Network.PlayerUpdatePacket player : players.values()) {
                        float distance = new Vector2(player.x, player.y).dst(d.getPosition());
                        if (distance < 300 && !player.isDead) {
                            Network.QuestUpdatePacket packet = new Network.QuestUpdatePacket();
                            packet.playerId = player.playerId;
                            packet.questId = "KillBigDragon"; // same that in the quest
                            packet.progressAmount = 1;
                            server.sendToTCP(player.playerId, packet);
                        }
                    }
                });

                nextId++;
            }


            // Keep the server running in a separate thread
            new Thread(() -> {
                long lastTime = System.currentTimeMillis();
                while (true) {
                    long now = System.currentTimeMillis();
                    float delta = (now - lastTime) / 1000f;
                    lastTime = now;

                    // Collect all player positions from the update packets
                    Vector2[] playerPositions = players.values().stream()
                        .map(p -> new Vector2(p.x, p.y))
                        .toArray(Vector2[]::new);

                    Collection<Network.PlayerUpdatePacket> playerUpdates = players.values();

                    finalBoss.update(delta, playerUpdates);

                    if (finalBoss.isDead() && !deadFinalBosses.contains(1)) {
                        finalBossQuestTrigger.tryUpdateQuest(finalBoss.getPosition());
                        deadFinalBosses.add(1);
                    }

                    // Prepare and broadcast finalBoss update
                    Network.FinalBossUpdatePacket finalBossPacket = new Network.FinalBossUpdatePacket();
                    finalBossPacket.x = finalBoss.getPosition().x;
                    finalBossPacket.y = finalBoss.getPosition().y;
                    finalBossPacket.state = finalBoss.getState();
                    finalBossPacket.facingRight = finalBoss.facingRight;
                    finalBossPacket.health = finalBoss.getHealthPoint();
                    finalBossPacket.maxHealth = finalBoss.getMaxHealth();
                    server.sendToAllTCP(finalBossPacket);

                    // Handle FIREBALL_ATTACKING
                    if (finalBoss.getState() == FinalBossLogic.State.FIREBALL_ATTACKING && finalBoss.hasFired()) {
                        for (Vector2[] fire : finalBoss.getPendingFireballs()) {
                            Network.FireballPacket fbPacket = new Network.FireballPacket();
                            fbPacket.startX = fire[0].x;
                            fbPacket.startY = fire[0].y;
                            fbPacket.endX = fire[1].x;
                            fbPacket.endY = fire[1].y;
                            fbPacket.spawnTime = System.currentTimeMillis();
                            fbPacket.finalBossId = 1;

                            server.sendToAllTCP(fbPacket);
                            finalBossFireballs.add(new FinalBossFireball(fire[0], fire[1], 0.9f));
                        }
                        finalBoss.clearPendingFireballs();

                        if (finalBoss.getStateTime() >= finalBoss.currentAttackDuration) {
                            finalBoss.notifyFireballHandled();
                            finalBoss.stateTime = 0f;
                        }
                    }

                    // Handle SHOCKWAVE_ATTACKING
                    if (finalBoss.getState() == FinalBossLogic.State.SHOCKWAVE_ATTACKING && finalBoss.hasShockwaved()) {
                        if (!shockwaveSpawned) {
                            Vector2 center = finalBoss.getShockwaveCenter();
                            if (center != null) {
                                finalBossShockwaves.add(new FinalBossShockwave(center));

                                Network.ShockwavePacket swPacket = new Network.ShockwavePacket();
                                swPacket.x = center.x;
                                swPacket.y = center.y;
                                swPacket.spawnTime = System.currentTimeMillis();
                                swPacket.finalBossId = 1;

                                server.sendToAllTCP(swPacket);
                                shockwaveSpawned = true;
                            }
                        }

                        if (finalBoss.getStateTime() >= finalBoss.currentAttackDuration + 0.5f) {
                            finalBoss.notifyShockwaveHandled();
                            finalBoss.stateTime = 0f;
                            shockwaveSpawned = false;
                        }
                    }

                    // Send update packets of small dragons
                    for (Map.Entry<Integer, SmallDragonLogic> entry : dragons.entrySet()) {
                        int id = entry.getKey();
                        SmallDragonLogic d = entry.getValue();
                        d.update(delta, playerUpdates);


                        Network.SmallDragonUpdatePacket p = new Network.SmallDragonUpdatePacket();
                        p.enemyId = id;
                        p.x = d.getPosition().x;
                        p.y = d.getPosition().y;
                        p.state = d.getState();
                        p.facingRight = d.facingRight;
                        p.stateTime = d.getStateTime();
                        p.health = d.getHealthPoint();
                        p.maxHealth = d.getMaxHealth();

                        server.sendToAllTCP(p);
                    }

                    // Send update packets of big dragons
                    for (Map.Entry<Integer, BigDragonLogic> entry : bigDragons.entrySet()) {
                        int id = entry.getKey();
                        BigDragonLogic d = entry.getValue();
                        d.update(delta, playerUpdates);

                        if (d.isDead() && !deadBigDragons.contains(id)) {
                            bigDragonQuestTrigger.tryUpdateQuest(d.getPosition());
                            deadBigDragons.add(id);
                        }

                        Network.BigDragonUpdatePacket p = new Network.BigDragonUpdatePacket();
                        p.enemyId = id;
                        p.x = d.getPosition().x;
                        p.y = d.getPosition().y;
                        p.state = d.getState();
                        p.facingRight = d.facingRight;
                        p.stateTime = d.getStateTime();
                        p.health = d.getHealthPoint();
                        p.maxHealth = d.getMaxHealth();

                        server.sendToAllTCP(p);
                    }

                    // Check if the dragon fired a fireball.
                    for (SmallDragonLogic smallDragon : dragons.values()) {
                        if (smallDragon.hasFired()) {
                            Network.FireballPacket fbPacket = new Network.FireballPacket();
                            fbPacket.startX = smallDragon.getFireStartPos().x;
                            fbPacket.startY = smallDragon.getFireStartPos().y;
                            // Make it target middle of hitbox not coordinates
                            fbPacket.endX = smallDragon.getFireEndPos().x;
                            fbPacket.endY = smallDragon.getFireEndPos().y;
                            fbPacket.spawnTime = System.currentTimeMillis();
                            fbPacket.dragonId = 1;

                            server.sendToAllTCP(fbPacket);

                            float animationDuration = 0.9f;
                            Fireball fb = new Fireball(smallDragon.getFireStartPos(), smallDragon.getFireEndPos(), animationDuration);
                            fireballs.add(fb);

                            smallDragon.resetFireFlag();
                        }
                    }

                    for (BigDragonLogic bigDragon : bigDragons.values()) {
                         if (bigDragon.hasFired()) {
                            if (Math.random() < 0.5) {

                                Network.FireballPacket fbPacket = new Network.FireballPacket();
                                fbPacket.startX = bigDragon.getFireStartPos().x + 64;
                                fbPacket.startY = bigDragon.getFireStartPos().y + 64;
                                fbPacket.endX = bigDragon.getFireEndPos().x;
                                fbPacket.endY = bigDragon.getFireEndPos().y;
                                fbPacket.spawnTime = System.currentTimeMillis();
                                fbPacket.dragonId = 1;

                                server.sendToAllTCP(fbPacket);

                                float animationDuration = 0.9f;
                                Fireball fb = new Fireball(bigDragon.getFireStartPos(), bigDragon.getFireEndPos(), animationDuration);
                                fireballs.add(fb);
                                bigDragon.resetFireFlag();
                            } else {
                                Network.FireRingPacket rPacket = new Network.FireRingPacket();
                                rPacket.startX = bigDragon.getFireStartPos().x;
                                rPacket.startY = bigDragon.getFireStartPos().y;
                                rPacket.endX = bigDragon.getFireEndPos().x;
                                rPacket.endY = bigDragon.getFireEndPos().y;
                                rPacket.spawnTime = System.currentTimeMillis();
                                rPacket.dragonId = 1;
                                server.sendToAllTCP(rPacket);
                                RingOfFire r = new RingOfFire(bigDragon.getFireStartPos(), bigDragon.getFireEndPos());
                                fireRings.add(r);
                                bigDragon.resetFireFlag();

                            }
                        }
                    }

                    // Check collisions
                    checkCollisionForFireballs(delta);
                    checkCollisionForRingsOfFire(delta);
                    checkCollisionForShockwaves(delta);
                    checkCollisionForFinalBossFireballs(delta);

                    try {
                        Thread.sleep(50);
                    } catch (InterruptedException e) {
                        logger.log(Level.SEVERE, "Exception occurred", e);
                    }
                }
            }).start();

            server.addListener(new Listener() {
                @Override
                public void received(Connection connection, Object object) {
                    int playerId = connection.getID();
                    if (object instanceof Network.PlayerUpdatePacket) {
                        Network.PlayerUpdatePacket incoming = (Network.PlayerUpdatePacket) object;

                        Network.PlayerUpdatePacket update = players.getOrDefault(playerId, new Network.PlayerUpdatePacket());
                        update.playerId = playerId;
                        update.x = incoming.x;
                        update.y = incoming.y;
                        update.isRolling = incoming.isRolling;
                        update.isTurning = incoming.isTurning;
                        update.isDead = incoming.isDead;
                        update.isHit = incoming.isHit;
                        update.isMoving = incoming.isMoving;
                        update.stateTime = incoming.stateTime;
                        update.facingRight = incoming.facingRight;
                        update.attackId = incoming.attackId;
                        update.attackStartTime = incoming.attackStartTime;
                        update.attackEndTime = incoming.attackEndTime;
                        update.isAttacking = incoming.isAttacking;
                        handleAttackUpdate(incoming, playerId);

                        players.put(playerId, update);
                        server.sendToAllTCP(update);
                    } else if (object instanceof Network.HitPacket) {
                        Network.HitPacket hitPacket = (Network.HitPacket) object;
                        server.sendToAllTCP(hitPacket);
                    } else if (object instanceof Network.DragonDamagePacket) {
                        Network.DragonDamagePacket damagePacket = (Network.DragonDamagePacket) object;
                        applyDamageToDragon(damagePacket.dragonId);
                    } else if (object instanceof Network.FinalBossDamagePacket) {
                        Network.FinalBossDamagePacket damagePacket = (Network.FinalBossDamagePacket) object;
                        applyDamageToFinalBoss(damagePacket.finalBossId);
                    } else if (object instanceof Network.BigDragonDamagePacket) {
                        Network.BigDragonDamagePacket damagePacket = (Network.BigDragonDamagePacket) object;
                        applyDamageToBigDragon(damagePacket.dragonId);
                    }
                }

                @Override
                public void connected(Connection connection) {
                    for (Network.PlayerUpdatePacket existingPlayer : players.values()) {
                    }

                    // Send all existing players to the newly connected client
                    for (Network.PlayerUpdatePacket existingPlayer : players.values()) {
                        if (existingPlayer.playerId != 0) { // Ignore invalid player ID
                            connection.sendTCP(existingPlayer);
                        }
                    }

                    // Add the new player to the server list
                    Network.PlayerUpdatePacket newPlayer = new Network.PlayerUpdatePacket();
                    newPlayer.playerId = connection.getID();
                    newPlayer.x = 1000 + (players.size() * 50);
                    newPlayer.y = 1000;
                    players.put(newPlayer.playerId, newPlayer);

                    // Broadcast the new player to all clients
                    server.sendToAllTCP(newPlayer);
                }

                @Override
                public void disconnected(Connection connection) {
                    int playerId = connection.getID();
                    players.remove(playerId);

                    Network.DisconnectPacket packet = new Network.DisconnectPacket();
                    packet.playerId = playerId;
                    server.sendToAllTCP(packet);

                }
            });
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to start the server due to an IOException", e);
        }
    }

    /**
     * Control that a player is in the attack range.
     * @param attackerX Cord X.
     * @param attackerY Cord Y.
     * @param facingRight Where attacker is facing.
     * @param targetX Target cord X.
     * @param targetY Target cord Y.
     * @return bool was creature attacked or not.
     */
    private boolean isInAttackRange(float attackerX, float attackerY, boolean facingRight, float targetX, float targetY) {
        float dx = targetX - attackerX;
        float dy = targetY - attackerY;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        if (distance > 100) return false;

        float dirToTargetX = dx / distance;
        float dirToTargetY = dy / distance;

        float heroDirX = facingRight ? 1f : -1f;
        float heroDirY = 0f;

        float dot = dirToTargetX * heroDirX + dirToTargetY * heroDirY;

        return dot >= 0.707f;
    }

    /**
     * Sends hitPacket if creature was hit.
     * @param incoming Packet where attack started.
     * @param playerId Player id of attacker.
     */
    private void handleAttackUpdate(Network.PlayerUpdatePacket incoming, int playerId) {
        int lastId = lastProcessedAttack.getOrDefault(playerId, -1);

        if (incoming.isAttacking && incoming.attackId != lastId) {
            lastProcessedAttack.put(playerId, incoming.attackId);

            Vector2 coneOrigin = new Vector2(incoming.x + 60, incoming.y);
            Vector2 coneDir = incoming.facingRight ? new Vector2(1f, 0f) : new Vector2(-1f, 0f);

            for (Network.PlayerUpdatePacket target : players.values()) {
                if (target.playerId == playerId) continue;
                Rectangle pBox = makePlayerBox(target);
                if (boxOverlapsCone(coneOrigin, coneDir, MELEE_RANGE, MELEE_HALF_ANGLE, pBox)) {
                    Network.HitPacket hitPacket = new Network.HitPacket();
                    hitPacket.playerId = target.playerId;
                    server.sendToAllTCP(hitPacket);
                }
            }

            for (Map.Entry<Integer, SmallDragonLogic> entry : dragons.entrySet()) {
                int id = entry.getKey();
                SmallDragonLogic d = entry.getValue();
                if (d.isDead()) continue;

                Rectangle dBox = makeSmallDragonBox(d);
                if (boxOverlapsCone(coneOrigin, coneDir, MELEE_RANGE, MELEE_HALF_ANGLE, dBox)) {
                    applyDamageToDragon(id);
                }

            }

            for (Map.Entry<Integer, BigDragonLogic> entry : bigDragons.entrySet()) {
                int id = entry.getKey();
                BigDragonLogic d = entry.getValue();
                if (d.isDead()) continue;

                Rectangle dBox = makeBigDragonBox(d);
                if (boxOverlapsCone(coneOrigin, coneDir, MELEE_RANGE, MELEE_HALF_ANGLE, dBox)) {
                    applyDamageToBigDragon(id);
                }

            }

            FinalBossLogic finalBoss = finalBossDragons.get(1);
            float attackWidth = 100f;
            float attackHeight = 80f;

            float attackX = incoming.x + (incoming.facingRight ? 30f : -attackWidth - 30f);
            float attackY = incoming.y;

            Rectangle playerAttackBox = new Rectangle(attackX, attackY, attackWidth, attackHeight);

            // FinalBoss hitbox
            float fullWidth = 512f;
            float fullHeight = 314f;
            float hitboxWidth = fullWidth * 0.5f;
            float hitboxHeight = fullHeight * 0.5f;

            Vector2 bossPos = finalBoss.getPosition();
            float offsetX = fullWidth * 0.25f;
            float offsetY = fullHeight * 0.1f;
            float tileSize = 32f;

            float shiftX = -8 * tileSize;
            float shiftY = 3 * tileSize;

            Rectangle bossHitbox = new Rectangle(
                bossPos.x + offsetX + shiftX,
                bossPos.y + offsetY + shiftY,
                hitboxWidth,
                hitboxHeight);

            // Collision check
            if (playerAttackBox.overlaps(bossHitbox)) {
                applyDamageToFinalBoss(1);
                if (isInAttackRange(incoming.x, incoming.y, incoming.facingRight, bossPos.x, bossPos.y)) {
                    applyDamageToFinalBoss(1);
                }
            }
        }
    }

    /**
     * Function to apply damage to the dragon
     * @param dragonId In case there is more than one dragon.
     */
    public void applyDamageToDragon(int dragonId) {
        SmallDragonLogic dragon = dragons.get(dragonId);
        if (dragon != null) {
            if (dragon.getInvulnerableTimer() > 0f) {
                return;
            }
            dragon.takeDamage();
            Network.SmallDragonUpdatePacket packet = new Network.SmallDragonUpdatePacket();
            packet.x = dragon.getPosition().x;
            packet.y = dragon.getPosition().y;
            packet.state = dragon.getState();
            packet.facingRight = dragon.facingRight;
            packet.stateTime = dragon.getStateTime();
            packet.enemyId = dragonId;

            server.sendToAllTCP(packet);
        }
    }

    /**
     * Function to apply damage to the dragon
     * @param dragonId In case there is more than one dragon.
     */
    public void applyDamageToBigDragon(int dragonId) {
        BigDragonLogic dragon = bigDragons.get(dragonId);
        if (dragon != null) {
            if (dragon.getInvulnerableTimer() > 0f) {
                return;
            }
            dragon.takeDamage();
            Network.BigDragonUpdatePacket packet = new Network.BigDragonUpdatePacket();
            packet.x = dragon.getPosition().x;
            packet.y = dragon.getPosition().y;
            packet.state = dragon.getState();
            packet.facingRight = dragon.facingRight;
            packet.stateTime = dragon.getStateTime();
            packet.enemyId = dragonId;

            server.sendToAllTCP(packet);
        }
    }

    /**
     * Function to apply damage to the finalBoss.
     * @param finalBossId In case there is more than one finalBoss.
     */
    public void applyDamageToFinalBoss(int finalBossId) {
        FinalBossLogic dragon = finalBossDragons.get(finalBossId);
        if (dragon != null) {
            dragon.takeDamage();
            Network.FinalBossUpdatePacket packet = new Network.FinalBossUpdatePacket();
            packet.x = dragon.getPosition().x;
            packet.y = dragon.getPosition().y;
            packet.state = dragon.getState();
            packet.facingRight = dragon.facingRight;
            packet.stateTime = dragon.getStateTime();

            server.sendToAllTCP(packet);
        }
    }

    /**
     * Make hitbox around the player
     * @param p player the hitbox is made around
     * @return hitbox of the player
     */
    private Rectangle makePlayerBox(Network.PlayerUpdatePacket p) {
        if (p.facingRight) {
            return new Rectangle(p.x + 45, p.y, 25, 40);
        } else {
            return new Rectangle(p.x + 55, p.y, 25, 40);

        }
    }

    /**
     * Make hitbox around the smallDragon
     * @param sd dragon to make hitbox around
     * @return hitbox of the smallDragon
     */
    private Rectangle makeSmallDragonBox(SmallDragonLogic sd) {
        if (sd.facingRight) {
            return new Rectangle(sd.getPosition().x + 25, sd.getPosition().y, 64, 35);
        } else {
            return new Rectangle(sd.getPosition().x + 40, sd.getPosition().y, 64, 35);
        }
    }

    /**
     * Make hitbox around bigDragon
     * @param bd ddragon to make the hitbox around
     * @return hitbox of the bigDragon
     */
    private Rectangle makeBigDragonBox(BigDragonLogic bd) {
        if (bd.facingRight) {
            if (bd.currentState == BigDragonLogic.State.ATTACKING) {
                return new Rectangle(bd.getPosition().x + 100, bd.getPosition().y + 60, 70, 110);
            } else {
                return new Rectangle(bd.getPosition().x + 100, bd.getPosition().y + 60, 100, 70);
            }
        } else {
            if (bd.currentState == BigDragonLogic.State.ATTACKING) {
                return new Rectangle(bd.getPosition().x + 75, bd.getPosition().y + 60, 70, 110);
            } else {
                return new Rectangle(bd.getPosition().x + 50, bd.getPosition().y + 60, 100, 70);
            }
        }
    }

    /**
     * Check if FinalBoss fireballs hit any players.
     * If collision is detected, apply damage to the player.
     * @param delta time step
     */
    private void checkCollisionForFinalBossFireballs(float delta) {
        ArrayList<FinalBossFireball> fireballsToRemove = new ArrayList<>();
        for (FinalBossFireball fb : finalBossFireballs) {
            fb.update(delta);
            if (!fb.isActive()) {
                fireballsToRemove.add(fb);
                continue;
            }

            Rectangle hb = fb.getHitbox();
            for (Network.PlayerUpdatePacket player : players.values()) {
                if (player.isDead) continue;

                if (hb.contains(player.x, player.y)) {
                    Network.PlayerDamagePacket damage = new Network.PlayerDamagePacket();
                    damage.playerId = player.playerId;
                    damage.damageAmount = 1;
                    server.sendToAllTCP(damage);

                    fireballsToRemove.add(fb);
                    break;
                }
            }
        }
        finalBossFireballs.removeAll(fireballsToRemove);
    }

    /**
     * Check if shockwave hits any players based on circular hitbox.
     * If collision is detected, apply damage to the player.
     * @param delta time step
     */
    private void checkCollisionForShockwaves(float delta) {
        ArrayList<FinalBossShockwave> shockwavesToRemove = new ArrayList<>();
        for (FinalBossShockwave sw : finalBossShockwaves) {
            sw.update(delta);
            if (!sw.isActive()) {
                shockwavesToRemove.add(sw);
                continue;
            }

            float radius = sw.getHitRadius();
            Vector2 center = sw.getCenter();
            float radiusSquared = radius * radius;

            for (Network.PlayerUpdatePacket player : players.values()) {
                if (player.isDead) continue;

                if (sw.shouldDamagePlayer(player.playerId, new Vector2(player.x, player.y))) {
                    Network.PlayerDamagePacket damage = new Network.PlayerDamagePacket();
                    damage.playerId = player.playerId;
                    damage.damageAmount = 1;
                    server.sendToAllTCP(damage);
                }
            }
        }
        finalBossShockwaves.removeAll(shockwavesToRemove);
    }

    /**
     * Check if fireball hitbox overlaps with any of players
     * If collision is detected apply damage
     * @param delta time how far in animation is
     */
    private void checkCollisionForFireballs(float delta) {
        ArrayList<Fireball> fireballsToRemove = new ArrayList<>();
        for (Fireball fb : fireballs) {
            fb.update(delta);
            if (!fb.isActive()) {
                fireballsToRemove.add(fb);
                continue;
            }
            Rectangle hb = fb.getHitbox();
            for (Network.PlayerUpdatePacket player : players.values()) {
                Rectangle playerBox = makePlayerBox(player);
                if (hb.overlaps(playerBox)) {
                    Network.PlayerDamagePacket damagePacket = new Network.PlayerDamagePacket();
                    damagePacket.playerId = player.playerId;
                    damagePacket.damageAmount = 1;
                    server.sendToAllTCP(damagePacket);
                    break;
                }
            }
        }
        fireballs.removeAll(fireballsToRemove);
    }

    /**
     * Check if hitbox of firering overlaps with any player
     * If collision is detected apply damage to player
     * @param delta time to measure how far in animation is
     */
    private void checkCollisionForRingsOfFire(float delta) {
        ArrayList<RingOfFire> fireRingsToRemove = new ArrayList<>();
        for (RingOfFire r : fireRings) {
            r.update(delta);
            if (!r.isActive()) {
                fireRingsToRemove.add(r);
                continue;
            }

            Rectangle hb = r.getHitbox();
            for (Network.PlayerUpdatePacket player : players.values()) {
                Rectangle playerBox = makePlayerBox(player);
                if (hb.overlaps(playerBox)) {
                    Network.PlayerDamagePacket damage = new Network.PlayerDamagePacket();
                    damage.playerId = player.playerId;
                    damage.damageAmount = 1;
                    server.sendToAllTCP(damage);
                    break;
                }
            }
        }
        fireRings.removeAll(fireRingsToRemove);
    }

    private boolean boxOverlapsCone(Vector2 origin, Vector2 dir, float range, float halfAngle, Rectangle targetBox) {
        float cosHalf = (float) Math.cos(halfAngle);

        Vector2[] corners = new Vector2[]{
            new Vector2(targetBox.x, targetBox.y),
            new Vector2(targetBox.x + targetBox.width, targetBox.y),
            new Vector2(targetBox.x, targetBox.y + targetBox.height),
            new Vector2(targetBox.x + targetBox.width, targetBox.y + targetBox.height)
        };

        for (Vector2 corner : corners) {
            Vector2 toCorner = corner.cpy().sub(origin);
            float dist2 = toCorner.len2();
            if (dist2 > range * range) continue;

            toCorner.nor();
            if (dir.dot(toCorner) >= cosHalf) {
                return true;
            }
        }
        return false;
    }

    private List<Vector2> generateRandomSpawns(int count, float minX, float maxX, float minY, float maxY) {
        List<Vector2> spawns = new ArrayList<>(count);
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        for (int i = 0; i < count; i++) {
            float x = rnd.nextFloat() * (maxX - minX) + minX;
            float y = rnd.nextFloat() * (maxY - minY) + minY;
            spawns.add(new Vector2(x, y));
        }
        return spawns;
    }
}
