package ee.taltech.iti0301.game;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Vector2;

public class KeyboardAdapter extends InputAdapter {

    private boolean leftPressed;
    private boolean rightPressed;
    private boolean upPressed;
    private boolean downPressed;
    private boolean spacePressed;
    private boolean tKeyPressed;
    private boolean qKeyPressed;
    private boolean tabKeyPressed;
    private boolean lKeyPressed;
    private boolean eKeyPressed;
    private boolean mKeyPressed;

    private boolean leftMousePressed;

    private final Vector2 direction =  new Vector2();

    /**
     * Called when a key is pressed down.
     *
     * @param keycode The code of the key that was pressed.
     * @return false to allow other input processors to handle this event as well.
     */
    @Override
    public boolean keyDown(int keycode) {
        if (keycode == Input.Keys.A) leftPressed = true;
        if (keycode == Input.Keys.D) rightPressed = true;
        if (keycode == Input.Keys.W) upPressed = true;
        if (keycode == Input.Keys.S) downPressed = true;
        if (keycode == Input.Keys.SPACE) spacePressed = true;
        if (keycode == Input.Keys.T) tKeyPressed = true;
        if (keycode == Input.Keys.Q) qKeyPressed = true;
        if (keycode == Input.Keys.TAB) tabKeyPressed = true;
        if (keycode == Input.Keys.L) lKeyPressed = true;
        if (keycode == Input.Keys.E) eKeyPressed = true;
        if (keycode == Input.Keys.M) mKeyPressed = true;

        return false;
    }

    public boolean isTKeyJustPressed() {
        boolean pressed = tKeyPressed;
        tKeyPressed = false;
        return pressed;
    }

    public boolean isSpaceJustPressed() {
        boolean pressed = spacePressed;
        spacePressed = false;
        return pressed;
    }

    public boolean isLeftMouseJustPressed() {
        boolean pressed = leftMousePressed;
        leftMousePressed = false;
        return pressed;
    }

    public boolean isQKeyJustPressed() {
        if (qKeyPressed) {
            qKeyPressed = false;
            return true;
        }
        return false;
    }

    public boolean isTabKeyJustPressed() {
        if (tabKeyPressed) {
            tabKeyPressed = false;
            return true;
        }
        return false;
    }

    public boolean isLKeyJustPressed() {
        if (lKeyPressed) {
            lKeyPressed = false;
            return true;
        }
        return false;
    }

    public boolean isEKeyJustPressed() {
        if (eKeyPressed) {
            eKeyPressed = false;
            return true;
        }
        return false;
    }

    public boolean isMKeyJustPressed() {
        if (mKeyPressed) {
           mKeyPressed = false;
           return true;
        }
        return false;
    }

    /**
     * Functions to control mouse buttons
     * @param screenX The x coordinate, origin is in the upper left corner
     * @param screenY The y coordinate, origin is in the upper left corner
     * @param pointer the pointer for the event.
     * @param button the button
     * @return bool
     */
    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (button == Input.Buttons.LEFT) leftMousePressed = true;
        return false;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        if (button == Input.Buttons.LEFT) leftMousePressed = false;
        return false;
    }
    /**
     * Called when a key is released.
     *
     * @param keycode The code of the key that was released.
     * @return false to allow other input processors to handle this event as well.
     */
    @Override
    public boolean keyUp(int keycode) {
        if (keycode == Input.Keys.A) leftPressed = false;
        if (keycode == Input.Keys.D) rightPressed = false;
        if (keycode == Input.Keys.W) upPressed = false;
        if (keycode == Input.Keys.S) downPressed = false;
        if (keycode == Input.Keys.SPACE) spacePressed = false;
        if (keycode == Input.Keys.Q) qKeyPressed = false;
        if (keycode == Input.Keys.TAB) tabKeyPressed = false;
        if (keycode == Input.Keys.L) lKeyPressed = false;
        if (keycode == Input.Keys.E) eKeyPressed = false;
        if (keycode == Input.Keys.M) mKeyPressed = false;

        return false;
    }

    /**
     * Called when the mouse is moved. Not used in this input adapter. (For future development).
     *
     * @param screenX X coordinate of the mouse.
     * @param screenY Y coordinate of the mouse.
     * @return false as this implementation does not use mouse input.
     */
    @Override
    public boolean mouseMoved(int screenX, int screenY) {
        return false;
    }

    /**
     * Computes the current direction based on WASD input.
     *
     * @return A Vector2 representing the direction (-1, 0, 1 on each axis).
     */
    public Vector2 getDirection() {
        direction.set(0, 0);

        if (leftPressed) direction.add(-1f, 0);
        if (rightPressed) direction.add(1f, 0);
        if (upPressed) direction.add(0, 1f);
        if (downPressed) direction.add(0, -1f);

        return direction;
    }
}
