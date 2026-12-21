package ee.taltech.iti0301.game.dialogue_system;

import com.badlogic.gdx.utils.Array;

public class Dialogue {
    private final Array<DialogueLine> lines;
    private int currentIndex = 0;

    public Dialogue(Array<DialogueLine> lines) {
        this.lines = lines;
    }

    public DialogueLine getCurrentLine() {
        return lines.get(currentIndex);
    }

    public boolean hasNext() {
        return currentIndex < lines.size - 1;
    }

    public void next() {
        if (hasNext()) currentIndex++;
    }

    public boolean isFinished() {
        return currentIndex >= lines.size;
    }

    public void reset() {
        currentIndex = 0;
    }
}

