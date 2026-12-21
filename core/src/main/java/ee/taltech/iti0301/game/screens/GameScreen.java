package ee.taltech.iti0301.game.screens;

import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.utils.Array;
import ee.taltech.iti0301.game.Core;
import ee.taltech.iti0301.game.Network;
import ee.taltech.iti0301.game.MainHero;
import ee.taltech.iti0301.game.KeyboardAdapter;
import com.esotericsoftware.kryonet.Client;
import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Listener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import ee.taltech.iti0301.game.deathoverlay.DeathOverlay;
import ee.taltech.iti0301.game.dialogue_system.DialogueRenderer;
import ee.taltech.iti0301.game.hud.Hud;
import ee.taltech.iti0301.game.hud.Minimap;

import ee.taltech.iti0301.game.objects.ObjectToInteract;
import ee.taltech.iti0301.game.objects.book.Book;
import ee.taltech.iti0301.game.objects.book.BookInCamp;
import ee.taltech.iti0301.game.objects.book.BookInVillage;
import ee.taltech.iti0301.game.objects.book.DeadCaptainBody;
import ee.taltech.iti0301.game.projectile.FinalBossFireball;
import ee.taltech.iti0301.game.projectile.FinalBossShockwave;
import ee.taltech.iti0301.game.npclogic.princess.Princess;
import ee.taltech.iti0301.game.projectile.Fireball;
import ee.taltech.iti0301.game.projectile.RingOfFire;
import ee.taltech.iti0301.game.quests.QuestManager;
import ee.taltech.iti0301.game.quests.chain.PrincessQuestChainManager;
import ee.taltech.iti0301.game.render.GameRenderer;
import ee.taltech.iti0301.game.render.object_render.ObjectRenderer;
import ee.taltech.iti0301.game.sounds.AudioManager;


public class GameScreen implements Screen {
    private Client client;
    private int playerId;
    private Queue<Network.PlayerUpdatePacket> playerQueue = new ConcurrentLinkedQueue<>();
    private HashMap<Integer, MainHero> otherPlayers;
    private Core game;
    private TiledMap tiledMap;

    private final int TILE_SIZE = 32;
    private final int MAP_WIDTH = 10000;
    private final int MAP_HEIGHT = 10000;

    private OrthographicCamera camera;
    private DynamicCamera dynamicCamera;
    private MainHero mainHero;
    private KeyboardAdapter keyboardAdapter;

    private boolean isFinalBossMusicPlaying = false;

    // Rolling state
    private boolean isRolling = false;
    private Vector2 rollStartPosition;
    private Vector2 rollTargetPosition;
    private float rollElapsedTime;
    private float rollDuration;

    private final Hud hud;
    private final Minimap minimap;
    private final Viewport viewport;
    private final OrthographicCamera hudCamera;

    private Array<Fireball> fireballs = new Array<>();
    private Array<RingOfFire> fireRings = new Array<>();
    private Array<FinalBossFireball> finalBossFireballs = new Array<>();
    private Array<FinalBossShockwave> finalBossShockwaves = new Array<>();
    private Texture fireTexture;  // loaded once, shared by all fireballs
    private Texture ringOfFireTexture;
    private Texture finalBossFireTexture;
    private Texture finalBossShockwaveTexture;
    private Texture mapTexture;
    private boolean mapVisible = false;

    private DeathOverlay deathOverlay;

    // Our new renderer instance
    private GameRenderer gameRenderer;

    private Princess princess = new Princess(7870, 1175);
    DialogueRenderer dialogueRenderer = new DialogueRenderer();
    private boolean hasStartedPrincessDialogue = false;
    private final BitmapFont talkFont = new BitmapFont();

    private final QuestManager questManager = new QuestManager();
    private final PrincessQuestChainManager princessQuestManager;

    private List<ObjectToInteract> worldObjects = new ArrayList<>();
    private ObjectRenderer objectRenderer = new ObjectRenderer();

    public GameScreen(Core game, MainHero mainHero, Client client, HashMap<Integer, MainHero> otherPlayers) {
        this.game = game;
        this.mainHero = mainHero;
        this.client = client;
        this.otherPlayers = otherPlayers;
        this.princessQuestManager = new PrincessQuestChainManager(game, questManager, dialogueRenderer);
        questManager.setCompletionListener(princessQuestManager::onQuestCompleted);

        fireTexture = new Texture(Gdx.files.internal("smallDragon/fireAttack.png"));
        finalBossFireTexture = new Texture(Gdx.files.internal("finalBoss/fireball123.png"));
        ringOfFireTexture = new Texture(Gdx.files.internal("dragon/ringOfFire.png"));
        finalBossShockwaveTexture = new Texture(Gdx.files.internal("finalBoss/shockwave.png"));
        mapTexture = new Texture(Gdx.files.internal("maps/MAP_LOCATIONS.png"));

        camera = new OrthographicCamera(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        dynamicCamera = new DynamicCamera(camera, 0.1f);
        dynamicCamera.getCamera().zoom = 0.75f;
        dynamicCamera.getCamera().update();

        // Create our GameRenderer instance.
        gameRenderer = new GameRenderer(
            this.game,
            camera,
            otherPlayers,
            mainHero,
            TILE_SIZE,
            MAP_WIDTH,
            MAP_HEIGHT,
            this,
            princess
        );

        this.tiledMap = GameRenderer.getTiledMap();

        hudCamera = new OrthographicCamera();
        hudCamera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        hudCamera.update();
        viewport = new FitViewport(Core.MENU_WIDTH, Core.MENU_HEIGHT, hudCamera);

        hud = new Hud(game.getBatch(), mainHero, questManager, game);

        minimap = new Minimap(GameRenderer.getTiledMap(), null, null, null);
        setupClientListener();
        deathOverlay = new DeathOverlay(mainHero);
        deathOverlay.setSfxVolume(game.sfxVolume);

        addAllObjects();
    }

    public void addAllObjects() {
        Book book = new Book(2490.7578f, 6643.1504f);
        BookInVillage bookInVillage = new BookInVillage(7607.462f, 8264.533f);
        BookInCamp bookInCamp = new BookInCamp(11606.696f, 7281.4834f);
        DeadCaptainBody deadCaptainBody = new DeadCaptainBody(11606.696f, 7250.4834f);
        worldObjects.add(book);
        worldObjects.add(bookInVillage);
        worldObjects.add(bookInCamp);
        worldObjects.add(deadCaptainBody);
    }

    /**
     * Function to spawn fireball
     * @param startPos Starting position of fireball
     * @param endPos Final position where fireball ends existing.
     */
    public void spawnFireball(Vector2 startPos, Vector2 endPos) {
        AudioManager.getInstance().playRoar();
        Fireball f = new Fireball(fireTexture, startPos, endPos);
        fireballs.add(f);
    }

    public void spawnFinalBossFireball(Vector2 startPos, Vector2 endPos) {
        FinalBossFireball fireball = new FinalBossFireball(finalBossFireTexture, startPos, endPos);
        finalBossFireballs.add(fireball);
    }

    public void spawnRingOfFire(Vector2 startPos, Vector2 endPos) {
        AudioManager.getInstance().playRoar();
        RingOfFire r = new RingOfFire(ringOfFireTexture, startPos, endPos);
        fireRings.add(r);
    }

    /**
     * Function to start Client-server part.
     */
    private void setupClientListener() {
        client.addListener(new Listener() {
            @Override
            public void received(Connection connection, Object object) {
                if (object instanceof Network.PlayerUpdatePacket) {
                    Network.PlayerUpdatePacket update = (Network.PlayerUpdatePacket) object;
                    synchronized(playerQueue) {
                        playerQueue.add(update);
                    }

                } else if (object instanceof Network.SmallDragonUpdatePacket) {
                    final Network.SmallDragonUpdatePacket dUpdate = (Network.SmallDragonUpdatePacket) object;
                    Gdx.app.postRunnable(new Runnable() {
                        @Override
                        public void run() {
                            gameRenderer.updateDragon(dUpdate.enemyId, dUpdate);
                        }
                    });
                } else if (object instanceof Network.FinalBossUpdatePacket) {
                    final Network.FinalBossUpdatePacket dUpdate = (Network.FinalBossUpdatePacket) object;
                    Gdx.app.postRunnable(new Runnable() {
                        @Override
                        public void run() {
                            gameRenderer.updateFinalBoss(dUpdate);
                        }
                    });
                } else if (object instanceof Network.BigDragonUpdatePacket) {
                    final Network.BigDragonUpdatePacket dUpdate = (Network.BigDragonUpdatePacket) object;
                    Gdx.app.postRunnable(new Runnable() {
                        @Override
                        public void run() {gameRenderer.updateBigDragon(dUpdate.enemyId, dUpdate);}
                    });
                } else if (object instanceof Network.FireballPacket) {
                    final Network.FireballPacket fbPacket = (Network.FireballPacket) object;
                    Gdx.app.postRunnable(() -> {
                        // Spawn the fireball using the packet data.
                        Vector2 startPos = new Vector2(fbPacket.startX, fbPacket.startY);
                        Vector2 endPos = new Vector2(fbPacket.endX, fbPacket.endY);
                        if (fbPacket.finalBossId == 1) {
                            spawnFinalBossFireball(startPos, endPos);
                        } else {
                            spawnFireball(startPos, endPos);
                        }
                    });
                } else if (object instanceof Network.PlayerDamagePacket) {
                    final Network.PlayerDamagePacket damagePacket = (Network.PlayerDamagePacket) object;
                    Gdx.app.postRunnable(() -> {
                        if (damagePacket.playerId == client.getID()) {
                            mainHero.gotDamage();
                        } else {
                            MainHero otherPlayer = otherPlayers.get(damagePacket.playerId);
                            if (otherPlayer != null) {
                                otherPlayer.gotDamage();
                            }
                        }
                    });
                } else if (object instanceof Network.QuestUpdatePacket) {
                    Network.QuestUpdatePacket packet = (Network.QuestUpdatePacket) object;

                    if (packet.playerId == client.getID()) {
                        questManager.updateProgress(packet.questId, packet.progressAmount);
                    }
                } else if (object instanceof Network.FireRingPacket) {
                    final Network.FireRingPacket frPacket = (Network.FireRingPacket) object;
                    Gdx.app.postRunnable(() -> {
                        // Spawn the fireball using the packet data.
                        Vector2 startPos = new Vector2(frPacket.startX, frPacket.startY);
                        Vector2 endPos = new Vector2(frPacket.endX, frPacket.endY);
                        spawnRingOfFire(startPos, endPos);
                    });
                } else if (object instanceof Network.ShockwavePacket) {
                    final Network.ShockwavePacket packet = (Network.ShockwavePacket) object;
                    Gdx.app.postRunnable(() -> {
                        Texture shockwaveTexture = new Texture(Gdx.files.internal("finalBoss/shockwave.png"));
                        Vector2 center = new Vector2(packet.x, packet.y);
                        FinalBossShockwave shockwave = new FinalBossShockwave(center, new TextureRegion(finalBossShockwaveTexture));
                        finalBossShockwaves.add(shockwave);
                        AudioManager.getInstance().playFinalBossShockwave();

                        float distanceToPlayer = mainHero.getPosition().dst(center);
                        if (distanceToPlayer < 1000f) {
                            float intensity = Math.max(8f, 30f - distanceToPlayer / 50f);
                            float duration = 1f;
                            dynamicCamera.shake(intensity, duration);
                        }
                    });
                }
            }
            @Override
            public void connected(Connection connection) {
                playerId = connection.getID();
            }
        });
    }

    @Override
    public void show() {
        keyboardAdapter = new KeyboardAdapter();

        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(hud.stage);
        multiplexer.addProcessor(keyboardAdapter);
        Gdx.input.setInputProcessor(multiplexer);

        AudioManager.getInstance().enableMusic(); // allowed
        AudioManager.getInstance().playBackgroundMusic();
    }

    @Override
    public void render(float delta) {
        if (princessQuestManager.shouldSwitchToFinalScreen()) {
            AudioManager.getInstance().stopBackgroundMusic();
            game.setScreen(new FinalScreen(game));
            dispose();
            princessQuestManager.resetFinalFlag();
            return;
        }

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        handlePlayerUpdates();
        handleInput(delta);
        handleCollision();
        updateCamera();

        checkFinalBossMusicTrigger();

        // Fireball logic
        for (int i = fireballs.size - 1; i >= 0; i--) {
            Fireball f = fireballs.get(i);
            f.update(delta);
            if (!f.isActive()) {
                fireballs.removeIndex(i);
            }
        }

        // Ring of fire logic
        for (int i = fireRings.size - 1; i >= 0; i--) {
            RingOfFire r = fireRings.get(i);
            r.update(delta);
            if (!r.isActive()) {
                fireRings.removeIndex(i);
            }
        }

        for (int i = finalBossShockwaves.size - 1; i >= 0; i--) {
            FinalBossShockwave shockwave = finalBossShockwaves.get(i);
            shockwave.update(delta);
            if (!shockwave.isActive()) {
                finalBossShockwaves.removeIndex(i);
            }
        }

        // Delegate all drawing to our GameRenderer.
        gameRenderer.render(delta, fireballs, fireRings, finalBossFireballs, finalBossShockwaves);

        drawObjectsAndText();

        if (mainHero.isDeathAnimationFinished() && !deathOverlay.isVisible()) {
            deathOverlay.show();
            AudioManager.getInstance().stopBackgroundMusic();
            if (isFinalBossMusicPlaying) {
                AudioManager.getInstance().stopFinalBossMusic();
                isFinalBossMusicPlaying = false;
                AudioManager.getInstance().stopBackgroundMusic();
            }
        }

        // render Princess
        game.getBatch().setProjectionMatrix(camera.combined);
        game.getBatch().begin();
        princess.getRenderer().update(delta);
        princess.getRenderer().render(game.getBatch());

        float distance = mainHero.getPosition().dst(princess.getPosition());

        // ===== SHOW "PRESS E TO TALK" IF NEAR AND NO DIALOGUE =====
        if (distance < 100f && !dialogueRenderer.isVisible()) {
            float pulse = (float) Math.abs(Math.sin(System.currentTimeMillis() / 300.0));
            float alpha = 0.7f + 0.3f * pulse;

            Color glowingYellow = new Color(1f, 0.85f, 0.3f, alpha);
            talkFont.setColor(glowingYellow);
            talkFont.getData().setScale(1.3f);

            GlyphLayout layout = new GlyphLayout(talkFont, "Press E to talk");

            float textX = princess.getPosition().x + 25 - layout.width / 2f;
            float textY = princess.getPosition().y + 65;

            talkFont.draw(game.getBatch(), layout, textX, textY);
        }
        game.getBatch().end();

        // ===== HANDLE DIALOGUE =====
        if (dialogueRenderer.isVisible()) {
            dialogueRenderer.update();
            game.getBatch().setProjectionMatrix(hudCamera.combined);
            game.getBatch().begin();
            dialogueRenderer.render(game.getBatch());
            game.getBatch().end();
        }

        deathOverlay.update(delta);
        deathOverlay.handleInput();

        // FinalBossFireBall
        for (int i = finalBossFireballs.size - 1; i >= 0; i--) {
            FinalBossFireball f = finalBossFireballs.get(i);
            f.update(delta);
            if (!f.isActive()) {
                finalBossFireballs.removeIndex(i);
            }
        }

        // It is for HUD and minimap.
        game.getBatch().setProjectionMatrix(hudCamera.combined);
        minimap.render(mainHero.getPosition(), mainHero, otherPlayers.values(), (OrthographicCamera) hud.stage.getCamera());

        if (mapVisible) {
            SpriteBatch batch = game.getBatch();
            game.getBatch().setProjectionMatrix(hudCamera.combined);
            batch.begin();

            game.getBatch().setColor(1,1,1,1f);
            game.getBatch().draw(mapTexture, 0, 0, viewport.getWorldWidth(), viewport.getWorldHeight());
            game.getBatch().setColor(1,1,1,1f);
            batch.end();
        }

        hud.update(delta);
        hud.stage.draw();
        hud.drawHudElements(game.getBatch());

        game.getBatch().begin();
        OrthographicCamera cam = new OrthographicCamera();
        cam.setToOrtho(false);
        cam.update();
        game.getBatch().setProjectionMatrix(cam.combined);
        deathOverlay.render(game.getBatch());
        game.getBatch().end();

        // For death screen.
        deathOverlay.applyChoice(mainHero, game);
    }

    // FOR OBJECTS (BOOKS)
    private void drawObjectsAndText() {
        drawWorldObjects();

        for (ObjectToInteract obj : worldObjects) {
            DialogueRenderer dr = obj.getDialogueRenderer();

            float distance = mainHero.getPosition().dst(obj.getPosition());
            if (obj.isInteracting() && distance > 120f) {
                obj.endInteraction();
                continue;
            }

            if (obj.isInteracting() && dr.isVisible()) {
                dr.update();

                game.getBatch().setProjectionMatrix(hudCamera.combined);
                game.getBatch().begin();
                dr.render(game.getBatch());
                game.getBatch().end();
            }

            if (!dr.isVisible() && obj.isInteracting()) {
                obj.endInteraction();
            }
        }
    }

    private void drawWorldObjects() {
        game.getBatch().setProjectionMatrix(camera.combined);
        game.getBatch().begin();
        objectRenderer.render(game.getBatch(), mainHero, worldObjects);
        game.getBatch().end();
    }

    // END OF BOOK LOGIC
    private void checkFinalBossMusicTrigger() {
        if (mainHero.isDead()) return;
        if (gameRenderer.getFinalBoss() == null) return;

        Vector2 bossPos = gameRenderer.getFinalBoss().getPosition();
        float distance = mainHero.getPosition().dst(bossPos);

        if (distance < 1200f && !isFinalBossMusicPlaying) {
            AudioManager.getInstance().stopBackgroundMusic(); // 👈 Stop background music
            AudioManager.getInstance().playFinalBossMusic();
            isFinalBossMusicPlaying = true;
        } else if (distance >= 1300f && isFinalBossMusicPlaying) {
            AudioManager.getInstance().stopFinalBossMusic();
            AudioManager.getInstance().playBackgroundMusic(); // 👈 Resume background music
            isFinalBossMusicPlaying = false;
        }
    }

    /**
     * Function to update players.
     */
    private void handlePlayerUpdates() {
        synchronized (playerQueue) {
            while (!playerQueue.isEmpty()) {
                Network.PlayerUpdatePacket update = playerQueue.poll();

                if (update.playerId == client.getID()) continue;

                MainHero player = otherPlayers.computeIfAbsent(update.playerId, id -> new MainHero(update.x, update.y));

                if (update.isTurning) {
                    // If the update says turning is active, start the turn if not already active.
                    if (!player.isTurnAnimationActive()) {
                        player.startTurn();
                    }
                } else {
                    player.setTurning(false);
                }


                player.setPosition(new Vector2(update.x, update.y));
                player.setStateTime(update.stateTime);
                player.setFacingRight(update.facingRight);
                player.setMoving(update.isMoving);
                player.setRolling(update.isRolling);
                player.setDead(update.isDead);
                player.setHit(update.isHit);
                player.setAttacking(update.isAttacking);
            }
        }
    }

    /**
     * Function to handle input from keyboard and mouse.
     * @param delta delta time.
     */
    private void handleInput(float delta) {
        Vector2 inputDirection = keyboardAdapter.getDirection();
        boolean ePressed = keyboardAdapter.isEKeyJustPressed();

        if (keyboardAdapter.isMKeyJustPressed()) {
            mapVisible = !mapVisible;
        }

        if (princess.isInteracting() && mainHero.getPosition().dst(princess.getPosition()) > 120f) {
            princess.endDialogue();
            dialogueRenderer.hide();
            hasStartedPrincessDialogue = false;
        }

        if (ePressed) {
            float distance = mainHero.getPosition().dst(princess.getPosition());
            if (!dialogueRenderer.isVisible() && distance < 100f) {
                princess.startDialogue();
                princessQuestManager.interact();
                return;
            }
        }

        if (ePressed) {
            for (ObjectToInteract obj : worldObjects) {
                if (!obj.isInteracting() && mainHero.getPosition().dst(obj.getPosition()) < 100f) {
                    obj.startInteraction();
                    return;
                }
            }
        }

        if (mainHero.isDead()) return;

        if (!mainHero.isRolling()) {
            float moveSpeed = 100f * delta;
            Vector2 moveStep = inputDirection.cpy().nor().scl(moveSpeed);

            if (canMove(mainHero.getPosition(), moveStep)) {
                if (moveStep.x > 0 && !mainHero.isFacingRight()) {
                    mainHero.setFacingRight(true);
                } else if (moveStep.x < 0 && mainHero.isFacingRight()) {
                    mainHero.setFacingRight(false);
                }

                mainHero.moveTo(moveStep);
                mainHero.setMoving(inputDirection.len() > 0.1f);
            }
        }

        if (keyboardAdapter.isTKeyJustPressed()) {
            mainHero.setFacingRight(!mainHero.isFacingRight());
        }

        if (keyboardAdapter.isLeftMouseJustPressed()) {
            mainHero.startAttack();
        }

        if (keyboardAdapter.isSpaceJustPressed() && !mainHero.isDead() && !mainHero.isTurning()) {
            startRolling(inputDirection);
        }

        if (keyboardAdapter.isQKeyJustPressed()) {
            mainHero.usePotion();
        }

        if (keyboardAdapter.isTabKeyJustPressed()) {
            hud.toggleQuestWindow();
        }

        if (keyboardAdapter.isLKeyJustPressed()) {
            hud.toggleFullQuestMenu();
        }

        handleRolling(delta);
    }


    private void handleObjectInteraction() {
        if (keyboardAdapter.isEKeyJustPressed()) {
            for (ObjectToInteract obj : worldObjects) {
                float distance = mainHero.getPosition().dst(obj.getPosition());

                if (!obj.isInteracting() && distance < 100f) {
                    obj.startInteraction();
                    break;
                }
            }
        }
    }


    private boolean canMove(Vector2 currentPos, Vector2 inputDirection) {
        Vector2 newPos = new Vector2(currentPos).add(inputDirection);
        return isValidPosition(newPos);
    }

    /**
     * Function that works with collision.
     * @param pos position of player.
     * @return boolean can you move to position.
     */
    private boolean isValidPosition(Vector2 pos) {
        float adjustedX = pos.x + 64;
        int tileX = (int)(adjustedX / TILE_SIZE);
        int tileY = (int)(pos.y / TILE_SIZE);

        if (tileX < 0 || tileX >= MAP_WIDTH || tileY < 0 || tileY >= MAP_HEIGHT) {
            return false;
        }

        // Check from top-most layer to bottom
        String[] layersInPriority = {"Deco2", "Decorations", "walls", "Ground"};

        for (String layerName : layersInPriority) {
            TiledMapTileLayer layer = (TiledMapTileLayer) gameRenderer.getTiledMap().getLayers().get(layerName);
            if (layer == null) {
                continue;
            }

            TiledMapTileLayer.Cell cell = layer.getCell(tileX, tileY);
            if (cell == null || cell.getTile() == null) continue;

            if (cell != null && cell.getTile() != null) {
                MapProperties props = cell.getTile().getProperties();
                int tileId = cell.getTile().getId();
                if (props.containsKey("collidable")) {
                    boolean isBlocked = props.get("collidable", Boolean.class);
                    if (isBlocked) return false;
                }
            }

            MapProperties props = cell.getTile().getProperties();
            if (props.containsKey("collidable") && props.get("collidable", Boolean.class)) {
                return false;
            }
        }

        // No blocking tile found
        return true;
    }



    /**
     * Function to handle rolling in the collision.
     * @param pos position of player.
     * @return new position of the player.
     */
    private Vector2 clampPosition(Vector2 pos) {
        float maxX = MAP_WIDTH * TILE_SIZE - 1;
        float maxY = MAP_HEIGHT * TILE_SIZE - 1;
        float clampedX = Math.max(0, Math.min(pos.x, maxX));
        float clampedY = Math.max(0, Math.min(pos.y, maxY));
        return new Vector2(clampedX, clampedY);
    }

    /**
     * Advances the hero's roll animation by the given time
     *
     * @param delta Time in seconds since the last frame; used to advance the roll animation
     */
    private void handleRolling(float delta) {
        if (isRolling) {
            rollElapsedTime += delta;
            float t = rollElapsedTime / rollDuration;
            if (t >= 1f) {
                t = 1f;
                isRolling = false;
                mainHero.setRolling(false);
            }
            Vector2 newPos = rollStartPosition.cpy().lerp(rollTargetPosition, t);
            mainHero.setPosition(newPos);
        }
    }

    /**
     * Initiates the hero's roll in the specified direction.
     *
     * @param inputDirection the direction vector in which the hero should roll
     */
    private void startRolling(Vector2 inputDirection) {
        if (!mainHero.isRolling() && !mainHero.isAttacking()) {
            mainHero.startRoll(inputDirection);
            rollStartPosition = mainHero.getPosition().cpy();
            float rollDistance = 120f;
            Vector2 direction = inputDirection.cpy().nor();
            rollTargetPosition = getFarthestAccessiblePosition(mainHero.getPosition(), direction, rollDistance, 1f);
            rollDuration = mainHero.getRollAnimationDuration();
            rollElapsedTime = 0f;
            isRolling = true;
        }
    }

    /**
     * Function to get farthest point to where you can make rolling.
     * @param start Starting rolling position.
     * @param direction Direction where you want to make roll
     * @param rollDistance Distance for you are rolling
     * @param stepSize Stepsize.
     * @return vector of point where you can move.
     */
    private Vector2 getFarthestAccessiblePosition(Vector2 start, Vector2 direction, float rollDistance, float stepSize) {
        Vector2 farthest = new Vector2(start);
        Vector2 normalizedDirection = new Vector2(direction).nor();
        Vector2 step = new Vector2(normalizedDirection).scl(stepSize);
        float distanceMoved = 0;
        while(distanceMoved < rollDistance) {
            Vector2 nextPos = new Vector2(farthest).add(step);
            if (!isValidPosition(nextPos)) {
                break;
            }
            farthest.set(nextPos);
            distanceMoved += stepSize;
        }
        return farthest;
    }

    public Hud getHud() {
        return hud;
    }

    /**
     * Validates the hero's position
     */
    private void handleCollision() {
        Vector2 previousPos = new Vector2(mainHero.getPosition());
        if (!isValidPosition(mainHero.getPosition())) {
            mainHero.setPosition(previousPos);
        } else {
            Vector2 clampedPos = clampPosition(mainHero.getPosition());
            if (!clampedPos.equals(mainHero.getPosition())) {
                mainHero.setPosition(clampedPos);
            }
        }
    }

    /**
     * Make camera lock onto player
     */
    private void updateCamera() {
        if (mainHero != null) {
            Vector3 target = new Vector3(mainHero.getPosition().x, mainHero.getPosition().y, 0);
            dynamicCamera.update(target);
        }
    }

    @Override
    public void resize(int width, int height) {}

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        if (fireTexture != null) fireTexture.dispose();
        hud.dispose();
        GameRenderer.dispose();
        deathOverlay.dispose();
    }
}
