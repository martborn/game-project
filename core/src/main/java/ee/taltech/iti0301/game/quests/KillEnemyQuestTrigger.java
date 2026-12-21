package ee.taltech.iti0301.game.quests;

import com.badlogic.gdx.math.Vector2;
import com.esotericsoftware.kryonet.Server;
import ee.taltech.iti0301.game.Network;

import java.util.Map;

public class KillEnemyQuestTrigger implements QuestEventTrigger {

    private final Server server;
    private final Map<Integer, Network.PlayerUpdatePacket> players;
    private final String questId;
    private final float radius;

    public KillEnemyQuestTrigger(Server server, Map<Integer, Network.PlayerUpdatePacket> players, String questId, float radius) {
        this.server = server;
        this.players = players;
        this.questId = questId;
        this.radius = radius;
    }

    @Override
    public void tryUpdateQuest(Vector2 eventLocation) {
        for (Network.PlayerUpdatePacket player : players.values()) {
            if (player.isDead) continue;

            float distance = new Vector2(player.x, player.y).dst(eventLocation);
            if (distance < radius) {
                Network.QuestUpdatePacket packet = new Network.QuestUpdatePacket();
                packet.playerId = player.playerId;
                packet.questId = questId;
                packet.progressAmount = 1;

                server.sendToTCP(player.playerId, packet);
            }
        }
    }
}
