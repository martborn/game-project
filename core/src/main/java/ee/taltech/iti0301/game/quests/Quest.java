package ee.taltech.iti0301.game.quests;

public class Quest {

    public enum Type { KILL, BOSS_FIGHT, TALK_TO_THE_WOMAN }
    public enum QuestState { MAIN, OPTIONAL }

    private final String id;
    private final String title;
    private final String description;
    private final Type type;
    private final String longDescription;

    private final QuestState questState;

    private final int goal;
    private int progress = 0;
    private boolean completed = false;

    public Quest(String id, String title, String description, Type type, int goal, String longDescription, QuestState questState) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.type = type;
        this.goal = goal;
        this.longDescription = longDescription;
        this.questState = questState;
    }

    public void addProgress(int amount) {
        if (!completed) {
            progress += amount;
            if (progress >= goal) {
                completed = true;
            }
        }
    }

    public QuestState getQuestState() {
        return questState;
    }

    public boolean isCompleted() {
        return completed;
    }

    public String getTitle() { return title; }

    public String getDescription() { return description; }

    public String getProgressText() {
        return progress + " / " + goal;
    }

    public String getStatusText() {
        return completed ? "Completed" : "In progress";
    }

    public String getId() { return id; }
}
