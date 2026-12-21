package ee.taltech.iti0301.game.projectile;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Interpolation;

import java.util.HashSet;
import java.util.Set;

public class FinalBossShockwave {
    private Vector2 center;
    private float duration = 2.0f;
    private float timeAlive = 0f;
    private boolean active = true;
    private final float startRadius = 60f;
    private final float endRadius = 1000f;

    private TextureRegion texture;
    private final Set<Integer> playersHit = new HashSet<>();
    private float currentRadius = startRadius;

    public FinalBossShockwave(Vector2 center, TextureRegion texture) {
        this.center = new Vector2(center);
        this.texture = texture;
    }

    public FinalBossShockwave(Vector2 center) {
        this.center = new Vector2(center);
        this.texture = null;
    }

    public void update(float delta) {
        float progress = timeAlive / duration;
        float easedProgress = Interpolation.pow2Out.apply(progress);
        currentRadius = MathUtils.lerp(startRadius, endRadius, easedProgress);
        timeAlive += delta;

        if (timeAlive >= duration) {
            active = false;
        }
    }

    public void render(Batch batch) {
        if (texture == null) return;
        float regionWidth = texture.getRegionWidth();
        float scale = (currentRadius * 2f) / regionWidth;

        float size = regionWidth * scale;
        batch.draw(texture,
            center.x - size / 2f,
            center.y - size / 2f,
            size, size
        );
    }


    public boolean isActive() {
        return active;
    }

    public float getHitRadius() {
        return currentRadius;
    }

    public Vector2 getCenter() {
        return center;
    }

    public boolean shouldDamagePlayer(int playerId, Vector2 playerPos) {
        if (playersHit.contains(playerId)) return false;

        float radius = getHitRadius();
        float dist = center.dst(playerPos);

        if (dist <= radius) {
            playersHit.add(playerId);
            return true;
        }
        return false;
    }
}
