package ee.taltech.iti0301.game;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;
import ee.taltech.iti0301.game.npclogic.BigDragonLogic;
import ee.taltech.iti0301.game.npclogic.FinalBossLogic;
import ee.taltech.iti0301.game.npclogic.SmallDragonLogic;
import ee.taltech.iti0301.game.screens.GameScreen;
import ee.taltech.iti0301.game.screens.MainMenuScreen;
import com.esotericsoftware.kryonet.Client;
import com.esotericsoftware.kryonet.Listener;
import com.esotericsoftware.kryonet.Connection;
import ee.taltech.iti0301.game.sounds.AudioManager;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Queue;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Core extends Game {

    private static final Logger logger = Logger.getLogger(Core.class.getName());

    public static final int MENU_WIDTH = 1920;
    public static final int MENU_HEIGHT = 1080;
    private final Queue<Network.PlayerUpdatePacket> playerQueue = new LinkedList<>();
    public SpriteBatch batch;
    private Texture image;
    private HashMap<Integer, MainHero> otherPlayers = new HashMap<>();
    private MainHero me;
    private boolean isGameRunning = false;
    private Client client;
    private Vector2 lastSentPosition = new Vector2(-1, -1);
    private float idleUpdateTimer = 0f;

    public float musicVolume = 0.125f;
    public float sfxVolume = 0.5f;

    public static void main(String[] args) {
        Core coreGame = new Core();
        coreGame.startClient();
    }

    /**
     * Called once on application start.
     * Initializes graphics, player, main menu screen, and starts the network client.
     */
    @Override
    public void create() {
        AudioManager.getInstance().loadAssets();
        batch = new SpriteBatch();
        image = new Texture("libgdx.png");
        // NEST LOCATIONS: (8700,3400)(12500,5250)(2000,5000)(2200,12000)(11500,9000)
        // FINALBOSS LOC: 7100, 12150
        // CASTLE LOC: 7871, 1175
        me = new MainHero(7871, 1175);
        this.setScreen(new MainMenuScreen(this));
        startClient();
    }

    public SpriteBatch getBatch() {
        return batch;
    }

    /**
     * Starts the actual game screen if not already running.
     * Sets the screen to GameScreen and passes in player and network references.
     */
    public void startGame() {
        if (!isGameRunning) {
            isGameRunning = true;
            this.setScreen(new GameScreen(this, me, client, otherPlayers));
        }
    }

    /**
     * Initializes and starts the Kryonet client.
     * Registers network classes, connects to the server, and sets up packet listeners.
     */
    private void startClient() {
        client = new Client();
        client.start();

        registerNetworkClasses();
        connectToServer();
        setupClientListener();
    }

    /**
     * Registers all classes that will be sent over the network using Kryo serialization.
     */
    private void registerNetworkClasses() {
        client.getKryo().register(Network.HitPacket.class);
        client.getKryo().register(Network.DisconnectPacket.class);
        client.getKryo().register(Network.MovePacket.class);
        client.getKryo().register(Network.ActionPacket.class);
        client.getKryo().register(Network.SmallDragonUpdatePacket.class);
        client.getKryo().register(Network.FinalBossUpdatePacket.class);
        client.getKryo().register(SmallDragonLogic.State.class);
        client.getKryo().register(FinalBossLogic.State.class);
        client.getKryo().register(Network.PlayerUpdatePacket.class);
        client.getKryo().register(java.util.HashMap.class);
        client.getKryo().register(java.util.ArrayList.class);
        client.getKryo().register(Vector2.class);
        client.getKryo().register(Network.FireballPacket.class);
        client.getKryo().register(Network.DragonDamagePacket.class);
        client.getKryo().register(Network.FinalBossDamagePacket.class);
        client.getKryo().register(Network.PlayerDamagePacket.class);
        client.getKryo().register(Network.BigDragonUpdatePacket.class);
        client.getKryo().register(BigDragonLogic.State.class);
        client.getKryo().register(Network.BigDragonDamagePacket.class);
        client.getKryo().register(Network.FireRingPacket.class);
        client.getKryo().register(Network.QuestUpdatePacket.class);
        client.getKryo().register(Network.ShockwavePacket.class);
        client.getKryo().register(FinalBossLogic.State.class);
    }

    /**
     * Attempts to connect the client to the game server.
     * Logs an error if the connection fails.
     */
    private void connectToServer() {
        try {
            // Server host can be overridden with -Dgame.server.host=<host> or the GAME_SERVER_HOST env variable.
            String host = System.getProperty("game.server.host", System.getenv().getOrDefault("GAME_SERVER_HOST", "localhost"));
            client.connect(5000, host, 8081, 8082);
            logger.info("Client connected!");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to connect to server", e);
        }
    }

    /**
     * Sets up a listener to handle incoming packets from the server.
     * Delegates packet handling to specific methods based on type.
     */
    private void setupClientListener() {
        client.addListener(new Listener() {
            @Override
            public void received(Connection connection, Object object) {

                if (object instanceof Network.PlayerUpdatePacket) {
                    handlePlayerUpdate((Network.PlayerUpdatePacket) object);
                } else if (object instanceof Network.HitPacket) {
                    handleHitPacket((Network.HitPacket) object);
                } else if (object instanceof Network.DisconnectPacket) {
                    handleDisconnect((Network.DisconnectPacket) object);
                }
            }
        });
    }

    /**
     * Handles incoming PlayerUpdatePacket from the server.
     * Adds the packet to a synchronized queue for later processing.
     *
     * @param update The packet containing updated player state.
     */
    private void handlePlayerUpdate(Network.PlayerUpdatePacket update) {
        synchronized (playerQueue) {
            playerQueue.add(update);
        }
    }

    /**
     * Handles HitPacket by triggering the 'hit' animation on the remote player.
     *
     * @param hitPacket The packet indicating a player has been hit.
     */
    private void handleHitPacket(Network.HitPacket hitPacket) {
        if (hitPacket.playerId == client.getID()) {
            me.gotDamage();
        } else {
            MainHero remotePlayer = otherPlayers.get(hitPacket.playerId);
            if (remotePlayer != null) {
                remotePlayer.gotDamage();
            }
        }
    }

    /**
     * Handles disconnection of a player by removing them from the tracked list.
     *
     * @param dp The packet indicating which player disconnected.
     */
    private void handleDisconnect(Network.DisconnectPacket dp) {
        otherPlayers.remove(dp.playerId);
    }

    /**
     * Called every frame. Delegates rendering to the active screen and sends updates if needed.
     */
    @Override
    public void render() {
        if (getScreen() != null) {
            super.render();
        }

        if (isGameRunning && me != null) {
            maybeSendPlayerUpdate();
        }
    }

    public void setIsGameRunning(boolean running) {
        this.isGameRunning = running;
    }

    /**
     * Sends updated player state to the server if movement or actions occurred,
     * or if the player has been idle too long.
     */
    private void maybeSendPlayerUpdate() {
        float x = me.getPosition().x;
        float y = me.getPosition().y;

        boolean positionChanged = (lastSentPosition.x != x || lastSentPosition.y != y);
        boolean rolling = me.isRolling();
        boolean turning = me.isTurning();
        float delta = com.badlogic.gdx.Gdx.graphics.getDeltaTime();
        idleUpdateTimer += delta;

        if (positionChanged || rolling || turning || (!me.isMoving() && idleUpdateTimer > 0.1f)) {
            idleUpdateTimer = 0f;
            Network.PlayerUpdatePacket packet = new Network.PlayerUpdatePacket();
            packet.playerId = client.getID();
            packet.x = x;
            packet.y = y;
            packet.isRolling = me.isRolling();
            packet.isTurning = me.isTurnAnimationActive();
            packet.isDead = me.isDead();
            packet.isHit = me.isHit();
            packet.isMoving = me.isMoving();
            packet.stateTime = me.getStateTime();
            packet.turnStateTime = me.getTurnStateTime();
            packet.isAttacking = me.isAttacking();
            if (me.isAttacking()) {
                packet.attackId = me.getCurrentAttackId();
                packet.attackStartTime = me.getAttackTimer();
                packet.attackEndTime = me.getAttackDuration();
            }

            float turnDuration = me.getTurnStateTime() > 0 ? me.getTurnAnimationDuration() : 0;
            packet.forceTurning = me.isTurning() || (me.getTurnStateTime() < turnDuration);

            packet.facingRight = me.isFacingRight();
            client.sendTCP(packet);
            lastSentPosition.set(x, y);
            idleUpdateTimer = 0;
        }
    }

    @Override
    public void dispose() {
        batch.dispose();
        me.dispose();
        super.dispose();
    }
}
