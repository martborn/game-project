package ee.taltech.iti0301.game.dialogue_system;

public class DialogueLine {
    private final String speaker;
    private final String text;

    public DialogueLine(String speaker, String text) {
        this.speaker = speaker;
        this.text = text;
    }

    public String getSpeaker() { return speaker; }
    public String getText() { return text; }
}

