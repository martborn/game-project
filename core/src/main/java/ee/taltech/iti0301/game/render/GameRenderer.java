package ee.taltech.iti0301.game.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import ee.taltech.iti0301.game.Core;
import ee.taltech.iti0301.game.MainHero;
import java.util.HashMap;
import java.util.Map;

import ee.taltech.iti0301.game.Network;
import ee.taltech.iti0301.game.npclogic.*;
import ee.taltech.iti0301.game.projectile.FinalBossFireball;
import ee.taltech.iti0301.game.projectile.FinalBossShockwave;
import ee.taltech.iti0301.game.npclogic.princess.Princess;
import ee.taltech.iti0301.game.projectile.Fireball;
import ee.taltech.iti0301.game.projectile.RingOfFire;
import ee.taltech.iti0301.game.screens.GameScreen;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import ee.taltech.iti0301.game.sounds.AudioManager;


public class GameRenderer {
    private Core game;
    private OrthographicCamera camera;
    private HashMap<Integer, MainHero> otherPlayers;
    private MainHero mainHero;
    private final int TILE_SIZE;
    private final int MAP_WIDTH;
    private final int MAP_HEIGHT;
    private static TiledMap tiledMap;
    private static OrthogonalTiledMapRenderer tiledMapRenderer;

    private Map<Integer, DragonRenderer> smallDragonRenderers = new HashMap<>();
    private Map<Integer, BigDragonRenderer> bigDragonRenderers = new HashMap<>();
    private FinalBossRenderer finalBossRenderer;
    private Princess princess;
    private GameScreen gameScreen;

    /**
     * Constructor for the GameRenderer responsible for rendering the game world, players, and projectiles.
     *
     * @param game Reference to the Core game instance.
     * @param camera The main camera used for world rendering.
     * @param otherPlayers Map of other (remote) players.
     * @param mainHero The local player.
     * @param tileSize Size (in pixels) of each tile.
     * @param mapWidth Width of the map in tiles.
     * @param mapHeight Height of the map in tiles.
     * @param gameScreen Reference to the GameScreen, passed for dragon rendering context.
     */
    public GameRenderer(Core game,
                        OrthographicCamera camera,
                        HashMap<Integer, MainHero> otherPlayers,
                        MainHero mainHero,
                        int tileSize,
                        int mapWidth,
                        int mapHeight,
                        GameScreen gameScreen,
                        Princess princess) {
        this.game = game;
        this.camera = camera;
        this.otherPlayers = otherPlayers;
        this.mainHero = mainHero;
        this.TILE_SIZE = tileSize;
        this.MAP_WIDTH = mapWidth;
        this.MAP_HEIGHT = mapHeight;
        this.gameScreen = gameScreen;
        this.princess = princess;
        TmxMapLoader.Parameters params = new TmxMapLoader.Parameters();
        params.generateMipMaps = false;

        tiledMap = new TmxMapLoader().load("maps/CASTLE_ONE.tmx", params);
        tiledMapRenderer = new OrthogonalTiledMapRenderer(tiledMap, 1f);
    }

    public void updateDragon(int id, Network.SmallDragonUpdatePacket d) {
        DragonRenderer r = smallDragonRenderers.get(id);
        if (r == null) {
            r = new DragonRenderer(d.x, d.y);
            r.setGameScreen(gameScreen);
            smallDragonRenderers.put(id, r);
        }
        r.getPosition().set(d.x, d.y);
        if (r.currentState != d.state) {
            r.currentState = d.state;
            r.stateTime    = 0f;
        }
        r.facingRight = d.facingRight;
        r.stateTime  = d.stateTime;
        r.setHealth(d.health);
        r.setMaxHealth(d.maxHealth);
    }

    /**
     * Updates or creates the FinalBoss using the latest network state.
     *
     * @param dUpdate The update packet received from the server containing the dragon's state and position.
     */
    public void updateFinalBoss(Network.FinalBossUpdatePacket dUpdate) {
        int previousHealth = finalBossRenderer != null ? finalBossRenderer.getHealth() : dUpdate.health;

        if (finalBossRenderer == null) {
            finalBossRenderer = new FinalBossRenderer(dUpdate.x, dUpdate.y);
            finalBossRenderer.setGameScreen(gameScreen);
            finalBossRenderer.currentState = dUpdate.state;
            finalBossRenderer.facingRight = dUpdate.facingRight;
            finalBossRenderer.stateTime = dUpdate.stateTime;
            finalBossRenderer.setHealth(dUpdate.health);
            finalBossRenderer.setMaxHealth(dUpdate.maxHealth);

            gameScreen.getHud().setFinalBoss(finalBossRenderer);
        } else {
            finalBossRenderer.facingRight = dUpdate.facingRight;
            finalBossRenderer.getPosition().set(dUpdate.x, dUpdate.y);

            FinalBossLogic.State previousState = finalBossRenderer.currentState;
            FinalBossLogic.State newState = dUpdate.state;

            boolean stateChanged = previousState != newState;

            if (stateChanged) {
                finalBossRenderer.stateTime = 0f;
                finalBossRenderer.resetAttackSounds();

                if (newState == FinalBossLogic.State.DYING && !finalBossRenderer.hasPlayedDeathSound()) {
                    AudioManager.getInstance().playFinalBossDeath();
                    finalBossRenderer.markDeathSoundPlayed();
                }

                if (newState == FinalBossLogic.State.FIREBALL_ATTACKING && !finalBossRenderer.hasPlayedFireAttackSound()) {
                    AudioManager.getInstance().playFinalBossFireAttack();
                    finalBossRenderer.markFireAttackSoundPlayed();
                }
            }

            finalBossRenderer.currentState = newState;

            finalBossRenderer.setHealth(dUpdate.health);
            finalBossRenderer.setMaxHealth(dUpdate.maxHealth);
        }
    }

    public void updateBigDragon(int id, Network.BigDragonUpdatePacket d) {
        BigDragonRenderer r = bigDragonRenderers.get(id);
        if (r == null) {
            r = new BigDragonRenderer(d.x, d.y);
            r.setGameScreen(gameScreen);
            bigDragonRenderers.put(id, r);
        }
        r.getPosition().set(d.x, d.y);
        if (r.currentState != d.state) {
            r.currentState = d.state;
            r.stateTime    = 0f;
        }
        r.facingRight = d.facingRight;
        r.stateTime  = d.stateTime;
        r.setHealth(d.health);
        r.setMaxHealth(d.maxHealth);
    }

    /**
     * Renders the full game frame: world, players, dragon (if exists), and fireballs.
     *
     * @param delta Time elapsed since last frame (used for animation timing).
     * @param fireballs A list of currently active fireballs to be rendered.
     */
    public void render(float delta, Array<Fireball> fireballs, Array<RingOfFire> fireRings, Array<FinalBossFireball> finalBossFireballs, Array<FinalBossShockwave> finalBossShockwaves) {
        tiledMapRenderer.setView(camera);
        tiledMapRenderer.render();
        // All sprite-drawing
        SpriteBatch batch = game.getBatch();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        renderWorld();

        renderPlayers();

        for (DragonRenderer r : smallDragonRenderers.values()) {
            r.stateTime += delta;
            r.render(batch);
        }
        for (BigDragonRenderer r : bigDragonRenderers.values()) {
            r.stateTime += delta;
            r.render(batch);
        }
        if (finalBossRenderer != null) {
            finalBossRenderer.stateTime += delta;
            finalBossRenderer.render(batch);
        }
        // Draw fireballs.
        for (Fireball f : fireballs) {
            f.render(batch);
        }

        // Draw shockwave.
        for (FinalBossShockwave s : finalBossShockwaves) {
            s.render(batch);
        }

        // Draw finalboss fireballs
        for (FinalBossFireball f : finalBossFireballs) {
            f.render(batch);
        }

        // Draw fireRings.
        for (RingOfFire fireRing : fireRings) {
            fireRing.render(batch);
        }
        batch.end();

        // Draw healthbars
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        if (finalBossRenderer != null) {
            drawTopBossHealthBar(finalBossRenderer);
        }
        for (DragonRenderer r : smallDragonRenderers.values()) {
            drawHealthBar(r);
        }
        for (BigDragonRenderer r : bigDragonRenderers.values()) {
            drawHealthBar(r);
        }
        shapeRenderer.end();

    }

    public static TiledMap getTiledMap() {
        return tiledMap;
    }

    /**
     * Renders the visible portion of the tile map around the camera.
     * Uses extra margin tiles beyond the viewport for smoother scrolling.
     */
    private void renderWorld() {
        // Use the camera to only draw what's visible
        tiledMapRenderer.setView(camera);

        tiledMapRenderer.render();
    }


    /**
     * Renders the main player and all other remote players to the world.
     */
    private void renderPlayers() {
        // Render local hero with its own input
        if (mainHero != null) {
            mainHero.render(game.getBatch(), false, false, null, false);
        }
        // Render remote players without local input
        for (MainHero player : otherPlayers.values()) {
            if (player != null) {
                player.render(game.getBatch(), false, false, null, false);
            }
        }
    }

    /**
     * Draw healthbar for AIs
     * @param e parameters for drawing correct healthbar
     */
    private void drawHealthBar(HealthBarDrawable e) {
        Vector2 pos = e.getPosition();
        float w = e.getWidth();
        float hBar = 4f;
        float yOff = e.getHeight() - 20f;
        float pct = (float)e.getHealth() / e.getMaxHealth();

        shapeRenderer.setColor(Color.RED);
        shapeRenderer.rect(pos.x, pos.y + yOff, w, hBar);

        shapeRenderer.setColor(Color.GREEN);
        shapeRenderer.rect(pos.x, pos.y + yOff, w * pct, hBar);
    }

    /**
     * Draw healthbar for FinalBoss
     * @param e parameters for drawing the correct healthbar
     */
    private void drawHealthBarForFinalBoss(HealthBarDrawable e) {
        Vector2 pos = e.getPosition();
        float w = e.getWidth();
        float hBar = 4f;
        float yOff = e.getHeight();
        float pct = (float)e.getHealth() / e.getMaxHealth();

        shapeRenderer.setColor(Color.RED);
        shapeRenderer.rect(pos.x - 220f, pos.y + yOff, w, hBar);

        shapeRenderer.setColor(Color.GREEN);
        shapeRenderer.rect(pos.x -220f, pos.y + yOff, w * pct, hBar);
    }

    private void drawTopBossHealthBar(FinalBossRenderer boss) {
        if (boss == null || boss.getHealth() <= 0) return;

        // Use screen coordinates
        shapeRenderer.setProjectionMatrix(game.getBatch().getProjectionMatrix());

        float screenWidth = Gdx.graphics.getWidth();
        float barHeight = 40f;
        float padding = 10f;
        float healthPercent = boss.getHealth() / (float) boss.getMaxHealth();
        float filledWidth = screenWidth * healthPercent;

        // Background bar (gray)
        shapeRenderer.setColor(Color.DARK_GRAY);
        shapeRenderer.rect(0, Gdx.graphics.getHeight() - barHeight - padding, screenWidth, barHeight);

        // Health portion (red)
        shapeRenderer.setColor(Color.RED);
        shapeRenderer.rect(0, Gdx.graphics.getHeight() - barHeight - padding, filledWidth, barHeight);
    }

    public FinalBossRenderer getFinalBoss() {
        return finalBossRenderer;
    }

    private static ShapeRenderer shapeRenderer = new ShapeRenderer();

    public static void dispose() {
        shapeRenderer.dispose();
        if (tiledMap != null) {
            tiledMap.dispose();
        }
        if (tiledMapRenderer != null) {
            tiledMapRenderer.dispose();
        }
    }
}
