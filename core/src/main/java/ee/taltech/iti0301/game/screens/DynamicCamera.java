package ee.taltech.iti0301.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.MathUtils;

public class DynamicCamera {

    private OrthographicCamera camera;
    private float lerpFactor;

    // Shake parameters
    private float shakeDuration = 0f;
    private float shakeTimeLeft = 0f;
    private float shakeIntensity = 0f;

    public DynamicCamera(OrthographicCamera camera, float lerpFactor) {
        this.camera = camera;
        this.lerpFactor = lerpFactor;
    }

    public void update(Vector3 target) {
        // Apply camera shake if active
        if (shakeTimeLeft > 0) {
            shakeTimeLeft -= Gdx.graphics.getDeltaTime();
            float currentShakeIntensity = shakeIntensity * (shakeTimeLeft / shakeDuration); // fade out

            float offsetX = MathUtils.random(-1f, 1f) * currentShakeIntensity;
            float offsetY = MathUtils.random(-1f, 1f) * currentShakeIntensity;

            Vector3 shakenTarget = new Vector3(target.x + offsetX, target.y + offsetY, target.z);
            camera.position.lerp(shakenTarget, lerpFactor);
        } else {
            camera.position.lerp(target, lerpFactor);
        }

        camera.update();
    }

    public void shake(float intensity, float duration) {
        this.shakeIntensity = intensity;
        this.shakeDuration = duration;
        this.shakeTimeLeft = duration;
    }

    public OrthographicCamera getCamera() {
        return camera;
    }

    public void setLerpFactor(float lerpFactor) {
        this.lerpFactor = lerpFactor;
    }

}
