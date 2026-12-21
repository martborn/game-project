package ee.taltech.iti0301.game.hud;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.FitViewport;
import ee.taltech.iti0301.game.MainHero;

import java.util.Collection;

public class Minimap {

    private OrthographicCamera camera;
    private FitViewport viewport;
    private SpriteBatch batch;

    private Texture playerDot;
    private Texture otherDot;
    private Texture frame;

    private TextureRegion grass, wall, water;
    private TiledMap tiledMap;

    private final int TILE_SIZE = 32;
    private final int WIDTH = 300;
    private final int HEIGHT = 300;
    private final int SCREEN_X = 20;
    private final int SCREEN_Y = 20;

    private final int visibleTilesX = 50;
    private final int visibleTilesY = 50;

    private FrameBuffer frameBuffer;
    private TextureRegion miniRegion;

    public Minimap(TiledMap tiledMap, TextureRegion grass, TextureRegion wall, TextureRegion water) {
        this.tiledMap = tiledMap;
        this.grass = grass;
        this.wall = wall;
        this.water = water;

        camera = new OrthographicCamera();
        viewport = new FitViewport(WIDTH, HEIGHT, camera);
        batch = new SpriteBatch();

        playerDot = new Texture("dot_player.png");
        otherDot = new Texture("dot_other.png");
        frame = new Texture("minimap_frame.png");

        frameBuffer = new FrameBuffer(Pixmap.Format.RGBA8888, WIDTH, HEIGHT, false);
        miniRegion = new TextureRegion(frameBuffer.getColorBufferTexture());
        miniRegion.flip(false, true);
    }

    /**
     * Renders the minimap to a framebuffer and draws it on the screen.
     *
     * @param centerPos The center position (usually the main hero) to base the minimap view around.
     * @param mainHero The player character (drawn in the center of the minimap).
     * @param otherPlayers Other players to be drawn as blue dots on the minimap.
     * @param hudCamera The HUD camera used to render the final minimap to the screen.
     */
    public void render(Vector2 centerPos, MainHero mainHero, Collection<MainHero> otherPlayers, OrthographicCamera hudCamera) {
        prepareFrameBuffer();

        float tileScaleX = (float) WIDTH / visibleTilesX;
        float tileScaleY = (float) HEIGHT / visibleTilesY;

        float heroCol = centerPos.x / TILE_SIZE;
        float heroRow = centerPos.y / TILE_SIZE;

        int startCol = (int)(heroCol - visibleTilesX / 2);
        int startRow = (int)(heroRow - visibleTilesY / 2);

        batch.begin();
        renderTileMap(tileScaleX, tileScaleY, startCol, startRow);
        renderOtherPlayers(otherPlayers, tileScaleX, tileScaleY, startCol, startRow);
        renderMainHero(heroCol, heroRow, tileScaleX, tileScaleY, startCol, startRow);
        batch.end();

        frameBuffer.end();

        drawToHud(hudCamera);
    }

    /**
     * Begins the frame buffer and clears its contents.
     * Also sets up the minimap camera and projection matrix.
     */
    private void prepareFrameBuffer() {
        frameBuffer.begin();
        Gdx.gl.glClearColor(0, 0, 0, 0);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        camera.setToOrtho(false, WIDTH, HEIGHT);
        camera.update();
        batch.setProjectionMatrix(camera.combined);
    }

    /**
     * Renders the visible portion of the tile map to the minimap framebuffer.
     *
     * @param tileScaleX The width scaling factor for each tile on the minimap.
     * @param tileScaleY The height scaling factor for each tile on the minimap.
     * @param startCol Column of the top-left visible tile on the map.
     * @param startRow Row of the top-left visible tile on the map.
     */
    private void renderTileMap(float tileScaleX, float tileScaleY, int startCol, int startRow) {

        for (MapLayer rawLayer : tiledMap.getLayers()) {
            if (!(rawLayer instanceof TiledMapTileLayer)) continue;
            TiledMapTileLayer layer = (TiledMapTileLayer)rawLayer;

            for (int row = 0; row < visibleTilesY; row++) {
                for (int col = 0; col < visibleTilesX; col++) {
                    int mapCol = startCol + col;
                    int mapRow = startRow + row;

                    if (mapCol < 0 || mapRow < 0 || mapCol >= layer.getWidth() || mapRow >= layer.getHeight())
                        continue;

                    TiledMapTileLayer.Cell cell = layer.getCell(mapCol, mapRow);
                    if (cell == null || cell.getTile() == null)
                        continue;

                    TextureRegion tileRegion = cell.getTile().getTextureRegion();

                    float drawX = col * tileScaleX;
                    float drawY = row * tileScaleY;

                    batch.draw(tileRegion, drawX, drawY, tileScaleX, tileScaleY);
                }
            }
        }
    }

    /**
     * Renders other players as small dots on the minimap.
     *
     * @param players Collection of other players in the game.
     * @param tileScaleX The width scaling factor for each tile.
     * @param tileScaleY The height scaling factor for each tile.
     * @param startCol The top-left column of the visible minimap area.
     * @param startRow The top-left row of the visible minimap area.
     */
    private void renderOtherPlayers(Collection<MainHero> players, float tileScaleX, float tileScaleY, int startCol, int startRow) {
        for (MainHero player : players) {
            Vector2 pos = player.getPosition();
            float col = pos.x / TILE_SIZE;
            float row = pos.y / TILE_SIZE;

            float drawX = (col - startCol) * tileScaleX;
            float drawY = (row - startRow) * tileScaleY;

            batch.draw(otherDot, drawX - 2, drawY - 2, 4, 4);
        }
    }

    /**
     * Renders the main player (centered dot) on the minimap.
     *
     * @param heroCol Column coordinate of the player in tile units.
     * @param heroRow Row coordinate of the player in tile units.
     * @param tileScaleX Width scaling per tile on minimap.
     * @param tileScaleY Height scaling per tile on minimap.
     * @param startCol The top-left column of the minimap view.
     * @param startRow The top-left row of the minimap view.
     */
    private void renderMainHero(float heroCol, float heroRow, float tileScaleX, float tileScaleY, int startCol, int startRow) {
        float youX = (heroCol - startCol) * tileScaleX;
        float youY = (heroRow - startRow) * tileScaleY;
        batch.draw(playerDot, youX - 3, youY - 3, 6, 6);
    }

    /**
     * Draws the rendered minimap and its frame on the screen using the HUD camera.
     *
     * @param hudCamera The camera used for final rendering to the HUD.
     */
    private void drawToHud(OrthographicCamera hudCamera) {
        batch.setProjectionMatrix(hudCamera.combined);
        batch.begin();
        batch.draw(miniRegion, SCREEN_X, SCREEN_Y, miniRegion.getRegionWidth(), miniRegion.getRegionHeight());
        batch.draw(frame, SCREEN_X, SCREEN_Y, WIDTH, HEIGHT);
        batch.end();
    }

    public void dispose() {
        batch.dispose();
        playerDot.dispose();
        otherDot.dispose();
        frame.dispose();
        frameBuffer.dispose();
    }
}
