package ee.taltech.iti0301.game.quests;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;

public class QuestMenu {

    public enum QuestTab { ACTIVE, COMPLETED, FAILED }

    private final QuestManager questManager;
    private final BitmapFont font;
    private final Texture background;
    private final BitmapFont questTextFont;
    private final ShapeRenderer shapeRenderer = new ShapeRenderer();

    private QuestTab currentTab = QuestTab.ACTIVE;

    private static final float TAB_HITBOX_HEIGHT = 60f;
    private static final float TAB_HITBOX_Y_OFFSET = 27f;

    private static final float TAB_HITBOX_WIDTH_ACTIVE = 180f;
    private static final float TAB_HITBOX_WIDTH_COMPLETED = 220f;
    private static final float TAB_HITBOX_WIDTH_FAILED = 180f;

    public QuestMenu(QuestManager questManager, BitmapFont font) {
        this.questManager = questManager;
        this.font = font;
        this.background = new Texture("QuestBackGroundMenu.png");
        this.questTextFont = new BitmapFont();
        this.questTextFont.getData().setScale(2.5f); // only for text quest
        this.questTextFont.setColor(Color.WHITE);
    }

    public void render(SpriteBatch batch) {
        float x = 100;
        float y = Gdx.graphics.getHeight() - 100;
        float width = Gdx.graphics.getWidth() - 200;
        float height = Gdx.graphics.getHeight() - 200;

        batch.draw(background, x, y - height, width, height);

        float tabY = y - 20;
        font.getData().setScale(2.0f);

        float sectionWidth = width / 3f;
        float centerActive = x + sectionWidth * 0.5f;
        float centerCompleted = x + sectionWidth * 1.5f;
        float centerFailed = x + sectionWidth * 2.5f;

        drawTab(batch, "[Active]", centerActive - TAB_HITBOX_WIDTH_ACTIVE / 2, tabY, TAB_HITBOX_WIDTH_ACTIVE, currentTab == QuestTab.ACTIVE ? Color.GREEN : Color.LIGHT_GRAY);
        drawTab(batch, "[Completed]", centerCompleted - TAB_HITBOX_WIDTH_COMPLETED / 2, tabY, TAB_HITBOX_WIDTH_COMPLETED, currentTab == QuestTab.COMPLETED ? Color.GOLD : Color.LIGHT_GRAY);
        drawTab(batch, "[Failed]", centerFailed - TAB_HITBOX_WIDTH_FAILED / 2, tabY, TAB_HITBOX_WIDTH_FAILED, currentTab == QuestTab.FAILED ? Color.RED : Color.LIGHT_GRAY);

        batch.end();

        batch.begin();

        handleTabClick(centerActive, centerCompleted, centerFailed, tabY);

        float cursorY = tabY - 60;
        Array<Quest> list;
        switch (currentTab) {
            case ACTIVE:
                list = questManager.getActiveQuests();
                break;
            case COMPLETED:
                list = questManager.getCompletedQuests();
                break;
            case FAILED:
                list = questManager.getFailedQuests();
                break;
            default:
                list = new Array<>();
                break;
        }

        font.setColor(Color.WHITE);
        font.getData().setScale(1.3f);

        for (Quest quest : list) {
            cursorY = drawCenteredWrappedText(batch, "* \"" + quest.getTitle() + "\"", x, cursorY, width, questTextFont);
            cursorY = drawCenteredWrappedText(batch, quest.getDescription(), x, cursorY, width, questTextFont);
            cursorY -= 10;

            drawSeparatorLine(batch, x, cursorY + 5, width, questTextFont);
            cursorY -= 25;
        }
    }

    private void handleTabClick(float centerActive, float centerCompleted, float centerFailed, float tabY) {
        if (Gdx.input.justTouched()) {
            Vector2 click = new Vector2(Gdx.input.getX(), Gdx.graphics.getHeight() - Gdx.input.getY());

            float hitboxTop = tabY + TAB_HITBOX_HEIGHT / 2f - TAB_HITBOX_Y_OFFSET;
            float hitboxBottom = tabY - TAB_HITBOX_HEIGHT / 2f - TAB_HITBOX_Y_OFFSET;

            if (click.y >= hitboxBottom && click.y <= hitboxTop) {
                if (click.x >= centerActive - TAB_HITBOX_WIDTH_ACTIVE / 2f && click.x <= centerActive + TAB_HITBOX_WIDTH_ACTIVE / 2f) {
                    currentTab = QuestTab.ACTIVE;
                } else if (click.x >= centerCompleted - TAB_HITBOX_WIDTH_COMPLETED / 2f && click.x <= centerCompleted + TAB_HITBOX_WIDTH_COMPLETED / 2f) {
                    currentTab = QuestTab.COMPLETED;
                } else if (click.x >= centerFailed - TAB_HITBOX_WIDTH_FAILED / 2f && click.x <= centerFailed + TAB_HITBOX_WIDTH_FAILED / 2f) {
                    currentTab = QuestTab.FAILED;
                }
            }
        }
    }

    private void drawTab(SpriteBatch batch, String text, float x, float y, float width, Color color) {
        font.setColor(color);
        GlyphLayout layout = new GlyphLayout(font, text, color, width, Align.center, false);
        font.draw(batch, layout, x, y);
    }

    private float drawCenteredWrappedText(SpriteBatch batch, String text, float x, float y, float width, BitmapFont usedFont) {
        GlyphLayout layout = new GlyphLayout();
        layout.setText(usedFont, text, Color.WHITE, width - 40, Align.center, true);
        usedFont.draw(batch, layout, x + 20, y);
        return y - layout.height - 5f;
    }

    private void drawSeparatorLine(SpriteBatch batch, float x, float y, float width, BitmapFont usedFont) {
        GlyphLayout layout = new GlyphLayout(usedFont,
            "- - - - - - - - - - - - - - - - - - - - - - - - - - - - - - " +
                " - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -");
        usedFont.draw(batch, layout, x + (width - layout.width) / 2, y);
    }

    public void dispose() {
        background.dispose();
        shapeRenderer.dispose();
    }
}
