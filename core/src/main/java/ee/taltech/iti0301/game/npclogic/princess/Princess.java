package ee.taltech.iti0301.game.npclogic.princess;

import com.badlogic.gdx.math.Vector2;

public class Princess {

    private final Vector2 position;
    private boolean facingRight = true;
    private boolean isInteracting = false;
    private PrincessRenderer renderer;

    public Princess(float x, float y) {
        this.position = new Vector2(x, y);
        this.renderer = new PrincessRenderer(this);
    }

    public PrincessRenderer getRenderer() {
        return renderer;
    }

    public Vector2 getPosition() {
        return position;
    }

    public boolean isFacingRight() {
        return facingRight;
    }

    public void setFacingRight(boolean facingRight) {
        this.facingRight = facingRight;
    }

    public boolean isInteracting() {
        return isInteracting;
    }

    public void setInteracting(boolean interacting) {
        this.isInteracting = interacting;
    }

    // future dialog logic
    public void startDialogue() {
        isInteracting = true;
    }

    public void endDialogue() {
        isInteracting = false;
    }
}
