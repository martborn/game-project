package ee.taltech.iti0301.game.npclogic;

public interface HealthBarDrawable {
    com.badlogic.gdx.math.Vector2 getPosition();
    float getWidth();
    float getHeight();
    int getHealth();
    int getMaxHealth();
}
