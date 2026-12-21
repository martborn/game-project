package ee.taltech.iti0301.game.hud;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import ee.taltech.iti0301.game.Core;
import ee.taltech.iti0301.game.MainHero;
import ee.taltech.iti0301.game.npclogic.FinalBossRenderer;
import ee.taltech.iti0301.game.quests.Quest;
import ee.taltech.iti0301.game.quests.QuestManager;
import ee.taltech.iti0301.game.quests.QuestMenu;
import ee.taltech.iti0301.game.screens.MainMenuScreen;
import ee.taltech.iti0301.game.sounds.AudioManager;

public class Hud implements Disposable {

    private Core game;
    public Stage stage;
    private Viewport viewport;

    //score && time tracking variables
    private Integer worldTimer;
    private float timeCount;
    private static Integer score;
    private boolean timeUp;

    //Scene2D Widgets
    private Label countdownLabel, timeLabel, linkLabel;
    private static Label scoreLabel;

    // Custom HUD
    private Texture heartTexture;
    private BitmapFont font;
    private MainHero mainHero;

    private Texture weaponTexture;
    private Texture potionTexture;

    private Texture customSlotFrame;

    private QuestManager questManager;
    private boolean showQuestWindow = false;
    private boolean showFullQuestMenu = false;
    private QuestMenu questMenu;

    private BitmapFont questFont;
    private Texture spriteSheet;
    private TextureRegion questWindowRegion;
    private FinalBossRenderer finalBossRenderer;

    private Texture healthBarBg, healthBarFill;

    private ImageButton menuButton;
    private Texture menuButtonTexture;


    public Hud(SpriteBatch sb, MainHero hero, QuestManager questManager, Core game) {
        this.game = game;
        worldTimer = 250;
        timeCount = 0;
        score = 0;
        this.mainHero = hero;
        this.questManager = questManager;

        initStageAndViewport(sb);
        initLabels();
        loadAssets();
        Gdx.input.setInputProcessor(stage);
    }
    /**
     * Initializes the Stage and Viewport used for rendering the HUD.
     * @param sb The SpriteBatch used by the Stage.
     */
    private void initStageAndViewport(SpriteBatch sb) {
        viewport = new FitViewport(Core.MENU_WIDTH, Core.MENU_HEIGHT, new OrthographicCamera());
        stage = new Stage(viewport, sb);
    }

    public BitmapFont getQuestFont() {
        return questFont;
    }

    /**
     * Creates and configures the UI labels and places them on the screen using a table layout.
     */
    private void initLabels() {
        BitmapFont labelFont = new BitmapFont();
        labelFont.getData().setScale(2f);

        countdownLabel = new Label("00:00", new Label.LabelStyle(labelFont, Color.WHITE));
        scoreLabel = new Label(String.format("%06d", score), new Label.LabelStyle(new BitmapFont(), Color.WHITE));
        timeLabel = new Label("Time you hunting Dragons", new Label.LabelStyle(labelFont, Color.WHITE));

        Table table = new Table();
        table.top();
        table.setFillParent(true);
        table.add(timeLabel).colspan(2).center().padTop(10);
        table.row();
        table.add(countdownLabel).colspan(2).center().padTop(5);
        stage.addActor(table);
    }
    /**
     * Loads all textures and fonts required by the HUD.
     */
    private void loadAssets() {
        heartTexture = new Texture("pixel-heart.png");
        font = new BitmapFont();
        font.setColor(Color.WHITE);
        font.getData().setScale(3f);

        questFont = new BitmapFont();
        questFont.setColor(Color.WHITE);
        questFont.getData().setScale(1.6f);


        weaponTexture = new Texture("sword-icon.png");
        potionTexture = new Texture("potion-icon.png");
        customSlotFrame = new Texture("slots-frame.png");
        spriteSheet = new Texture("SpriteSheetQuest.png");
        questWindowRegion = new TextureRegion(spriteSheet, 0, 0, 256, 288);
        questMenu = new QuestMenu(questManager, questFont);

        initHealthBarTextures();

        menuButtonTexture = new Texture(Gdx.files.internal("menu-button.png"));
        TextureRegionDrawable drawable = new TextureRegionDrawable(new TextureRegion(menuButtonTexture));

        menuButton = new ImageButton(drawable);
        menuButton.setSize(80, 40);
        menuButton.setPosition(Core.MENU_WIDTH - 90f, Core.MENU_HEIGHT - 50f);
        stage.addActor(menuButton);

        menuButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.postRunnable(() -> {
                    AudioManager.getInstance().stopAllMusic();
                    game.setIsGameRunning(false);
                    game.setScreen(new MainMenuScreen(game));
                });
            }
        });

    }

    /**
     * Updates the in-game timer and displays the elapsed time on the HUD.
     * @param dt Delta time since the last frame.
     */
    public void update(float dt) {
        timeCount += dt;

        int totalSeconds = (int) timeCount;
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;

        countdownLabel.setText(String.format("%02d:%02d", minutes, seconds));

        stage.act(Gdx.graphics.getDeltaTime());
    }

    /**
     * Draws all custom HUD elements like health, inventory icons, and potion count.
     * @param batch SpriteBatch used for drawing the HUD.
     */
    public void drawHudElements(SpriteBatch batch) {
        stage.draw();
        batch.begin();

        drawHeart(batch);
        drawInventorySlots(batch);
        drawPotionCount(batch);

        if (shouldShowFinalBossHealthBar()) {
            drawFinalBossHealthBar(batch);
        }

        if (showQuestWindow) {
            drawQuestWindow(batch);
        }

        if (showFullQuestMenu) {
            questMenu.render(batch);
        }
        batch.end();
    }

    /**
     * Draws a heart icon representing player's health and overlays current HP value.
     * @param batch SpriteBatch used for rendering.
     */
    private void drawHeart(SpriteBatch batch) {
        float heartX = 20;
        float heartY = Core.MENU_HEIGHT - 50;
        float heartSize = 166;

        float drawX = heartX - 20;
        float drawY = heartY - 100;

        batch.draw(heartTexture, drawX, drawY, heartSize, heartSize);

        GlyphLayout layout = new GlyphLayout(font, String.valueOf(mainHero.getHealthPoint()));
        float textX = drawX + (heartSize - layout.width) / 2;
        float textY = drawY + (heartSize + layout.height) / 2;

        font.draw(batch, layout, textX, textY);
    }

    /**
     * Calculates a maximum icon size to keep scaling consistent across different textures.
     * @return A float value representing the final icon size to use.
     */
    private float getCappedIconSize() {
        int weaponW = weaponTexture.getWidth();
        int weaponH = weaponTexture.getHeight();
        int potionW = potionTexture.getWidth();
        int potionH = potionTexture.getHeight();

        int maxAllowedSize = 96;

        int maxWeapon = Math.min(Math.max(weaponW, weaponH), maxAllowedSize);
        int maxPotion = Math.min(Math.max(potionW, potionH), maxAllowedSize);

        return Math.max(64f, Math.max(maxWeapon, maxPotion));
    }

    /**
     * Draws slot frames and their corresponding icons (weapon, potion) on the HUD.
     * @param batch SpriteBatch used for rendering.
     */
    private void drawInventorySlots(SpriteBatch batch) {
        float iconSize = getCappedIconSize();
        float spacing = 50f;
        float offsetRight = 40f;
        float offsetBottom = 80f;

        float baseX = Core.MENU_WIDTH - iconSize * 2 - spacing - offsetRight;
        float baseY = offsetBottom;

        drawSlotFrame(batch, baseX, baseY, iconSize);
        drawSlotFrame(batch, baseX + iconSize + spacing, baseY, iconSize);

        drawItemIcon(batch, weaponTexture, baseX, baseY, iconSize);
        drawItemIcon(batch, potionTexture, baseX + iconSize + spacing, baseY, iconSize);
    }

    /**
     * Renders a decorative frame around an inventory slot.
     * @param batch SpriteBatch used for rendering.
     * @param x The x-coordinate of the slot.
     * @param y The y-coordinate of the slot.
     * @param iconSize Size of the icon inside the frame.
     */
    private void drawSlotFrame(SpriteBatch batch, float x, float y, float iconSize) {
        float frameSize = iconSize + 200f;
        float frameOffset = (frameSize - iconSize) / 2f;
        batch.draw(customSlotFrame, x - frameOffset, y - frameOffset, frameSize, frameSize);
    }

    /**
     * Draws an icon (such as a weapon or potion) in the given HUD position.
     * @param batch SpriteBatch used for rendering.
     * @param icon The texture of the item.
     * @param x The x-coordinate for rendering.
     * @param y The y-coordinate for rendering.
     * @param size The width and height to draw the icon.
     */
    private void drawItemIcon(SpriteBatch batch, Texture icon, float x, float y, float size) {
        batch.draw(icon, x, y, size, size);
    }

    /**
     * Displays the number of potions owned by the player as a number above the potion icon.
     * @param batch SpriteBatch used for rendering.
     */
    private void drawPotionCount(SpriteBatch batch) {
        float iconSize = getCappedIconSize();
        float spacing = 100f;
        float offsetRight = 40f;
        float offsetBottom = 80f;

        float baseX = Core.MENU_WIDTH - iconSize * 2 - spacing - offsetRight;
        float baseY = offsetBottom;

        String potionCount = String.valueOf(mainHero.getPotionCount());
        GlyphLayout layoutPotion = new GlyphLayout(font, potionCount);

        float textXPotion = baseX + iconSize + spacing + (iconSize - layoutPotion.width) / 2;
        float textYPotion = baseY + (iconSize + layoutPotion.height) / 2;

        font.draw(batch, layoutPotion, textXPotion, textYPotion);
    }

    public void toggleQuestWindow() {
        showQuestWindow = !showQuestWindow;
    }


    private void drawQuestWindow(SpriteBatch batch) {
        float padding = 25f;
        float x = 40;
        float y = Gdx.graphics.getHeight() - 160; // dawn

        float windowWidth = 256;
        float windowHeight = 288;
        batch.draw(questWindowRegion, x, y - windowHeight, windowWidth, windowHeight);


        questFont.getData().setScale(1.4f);
        questFont.getRegion().getTexture().setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        float textWidth = windowWidth - padding * 2;
        float cursorY = y - padding - 20;

        for (Quest quest : questManager.getActiveQuests()) {
            if (quest.getQuestState().equals(Quest.QuestState.OPTIONAL)) {
                cursorY = drawWrappedText(batch, "Current Quest:\n" + quest.getTitle(), x + padding, cursorY, textWidth);
                cursorY = drawWrappedText(batch, quest.getDescription(), x + padding, cursorY, textWidth);
                cursorY = drawWrappedText(batch, "Progress: " + quest.getProgressText(), x + padding, cursorY, textWidth);
                cursorY = drawWrappedText(batch, "Status: " + quest.getStatusText(), x + padding, cursorY, textWidth);
                cursorY -= 10;}
        }
    }

    public void toggleFullQuestMenu() {
        showFullQuestMenu = !showFullQuestMenu;
    }

    private void initHealthBarTextures() {
        Pixmap bg = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        bg.setColor(Color.DARK_GRAY);
        bg.fill();
        healthBarBg = new Texture(bg);
        bg.dispose();

        Pixmap fill = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        fill.setColor(Color.RED);
        fill.fill();
        healthBarFill = new Texture(fill);
        fill.dispose();
    }

    public void setFinalBoss(FinalBossRenderer finalBossRenderer) {
        this.finalBossRenderer = finalBossRenderer;
    }

    private void drawFinalBossHealthBar(SpriteBatch batch) {
        if (healthBarBg == null || healthBarFill == null) return;

        float screenWidth = viewport.getWorldWidth();
        float screenHeight = viewport.getWorldHeight();

        float totalBarWidth = screenWidth - 300f;
        float barHeight = 40f;
        float padding = 10f;
        float verticalOffset = 80f;

        float healthPercent = finalBossRenderer.getHealth() / (float) finalBossRenderer.getMaxHealth();
        float filledWidth = totalBarWidth * healthPercent;

        float barX = (screenWidth - totalBarWidth) / 2f;
        float barY = screenHeight - barHeight - padding - verticalOffset;

        float borderThickness = 4f;

        // Draw border
        batch.setColor(Color.BLACK);
        batch.draw(healthBarBg,
            barX - borderThickness, barY - borderThickness,
            totalBarWidth + 2 * borderThickness,
            barHeight + 2 * borderThickness
        );

        // Background
        batch.setColor(Color.DARK_GRAY);
        batch.draw(healthBarBg, barX, barY, totalBarWidth, barHeight);

        // Red fill
        batch.setColor(Color.RED);
        batch.draw(healthBarFill, barX, barY, filledWidth, barHeight);

        // Text
        batch.setColor(Color.WHITE);
        GlyphLayout layout = new GlyphLayout(font, "Dr. Kanter");
        float textX = barX + (totalBarWidth - layout.width) / 2f;
        float textY = barY + (barHeight + layout.height) / 2f;
        font.draw(batch, layout, textX, textY);
    }

    private boolean shouldShowFinalBossHealthBar() {
        if (finalBossRenderer == null || finalBossRenderer.getHealth() <= 0) {
            return false;
        }

        Vector2 heroPos = mainHero.getPosition();
        Vector2 bossPos = finalBossRenderer.getPosition();

        float distance = heroPos.dst(bossPos);
        return distance < 1200f;
    }

    @Override
    public void dispose() {
        stage.dispose();
        heartTexture.dispose();
        font.dispose();
        weaponTexture.dispose();
        potionTexture.dispose();
        customSlotFrame.dispose();
        questFont.dispose();
        if (healthBarBg != null) healthBarBg.dispose();
        if (healthBarFill != null) healthBarFill.dispose();
        spriteSheet.dispose();
    }

    private float drawWrappedText(SpriteBatch batch, String text, float x, float y, float wrapWidth) {
        GlyphLayout layout = new GlyphLayout();
        layout.setText(questFont, text, Color.WHITE, wrapWidth, Align.left, true);
        questFont.draw(batch, layout, x, y);
        return y - layout.height - 5f;
    }

    public boolean isTimeUp() {
        return timeUp;
    }

    public static Label getScoreLabel() {
        return scoreLabel;
    }

    public static Integer getScore() {
        return score;
    }
}
