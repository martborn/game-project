package ee.taltech.iti0301.game.quests;

import com.badlogic.gdx.utils.Array;

public class QuestManager {

    public interface QuestCompletionListener {
        void onQuestCompleted(String questId);
    }

    private Array<Quest> activeQuests = new Array<>();
    private Array<Quest> completedQuests = new Array<>();
    private Array<Quest> failedQuests = new Array<>();
    private QuestCompletionListener completionListener;

    public QuestManager() {
    }

    public void setCompletionListener(QuestCompletionListener listener) {
        this.completionListener = listener;
    }

    public void updateQuest(String id, int amount) {
        for (Quest quest : activeQuests) {
            if (quest.getTitle().equals(id)) {
                quest.addProgress(amount);
                break;
            }
        }
    }

    public Array<Quest> getActiveQuests() {
        return activeQuests;
    }

    public Array<Quest> getFailedQuests() {
        return failedQuests;
    }

    public void setFailedQuests(Array<Quest> failedQuests) {
        this.failedQuests = failedQuests;
    }

    public Array<Quest> getCompletedQuests() {
        return completedQuests;
    }

    public void setCompletedQuests(Array<Quest> completedQuests) {
        this.completedQuests = completedQuests;
    }

    public void updateProgress(String questId, int amount) {
        for (Quest quest : activeQuests) {
            if (quest.getId().equals(questId)) {
                quest.addProgress(amount);
                break;
            }
        }
        checkCompletedQuests();
    }

    public void checkCompletedQuests() {
        for (int i = activeQuests.size - 1; i >= 0; i--) {
            Quest quest = activeQuests.get(i);
            if (quest.isCompleted()) {
                activeQuests.removeIndex(i);
                completedQuests.add(quest);

                if (completionListener != null) {
                    completionListener.onQuestCompleted(quest.getId());
                }
            }
        }
    }

    public boolean hasActiveQuest(String questId) {
        for (Quest quest : activeQuests) {
            if (quest.getId().equals(questId)) {
                return true;
            }
        }
        return false;
    }

    public void addQuest(Quest quest) {
        if (!hasActiveQuest(quest.getId()) && !isCompleted(quest.getId())) {
            activeQuests.add(quest);
        }
    }

    public boolean isCompleted(String questId) {
        for (Quest quest : completedQuests) {
            if (quest.getId().equals(questId)) return true;
        }
        return false;
    }
}
