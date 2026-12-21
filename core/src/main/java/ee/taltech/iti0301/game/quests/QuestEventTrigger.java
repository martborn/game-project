package ee.taltech.iti0301.game.quests;

import com.badlogic.gdx.math.Vector2;

public interface QuestEventTrigger {
    void tryUpdateQuest(Vector2 eventLocation);
}
