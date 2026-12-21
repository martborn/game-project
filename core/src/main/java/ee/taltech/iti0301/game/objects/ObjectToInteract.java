package ee.taltech.iti0301.game.objects;

import com.badlogic.gdx.math.Vector2;
import ee.taltech.iti0301.game.dialogue_system.DialogueRenderer;

public abstract class ObjectToInteract {
    protected Vector2 position;
    protected boolean interacting = false;
    protected DialogueRenderer dialogueRenderer = new DialogueRenderer();

    public ObjectToInteract(float x, float y) {
        this.position = new Vector2(x, y);
    }

    public Vector2 getPosition() {
        return position;
    }

    public boolean isInteracting() {
        return interacting;
    }

    public DialogueRenderer getDialogueRenderer() {
        return dialogueRenderer;
    }

    public void startInteraction() {
        this.interacting = true;
    }

    public void endInteraction() {
        this.interacting = false;
        dialogueRenderer.hide();
    }

    public void startDialogue() {
        this.interacting = true;
        dialogueRenderer.show();
    }

    public void endDialogue() {
        this.interacting = false;
        dialogueRenderer.hide();
    }

    public abstract void update(float delta);

    public abstract String getHint(); // press e to do smth...
}
