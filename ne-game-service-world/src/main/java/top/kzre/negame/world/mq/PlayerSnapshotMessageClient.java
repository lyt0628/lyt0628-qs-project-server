package top.kzre.negame.world.mq;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class PlayerSnapshotMessageClient {
    private final KafkaTemplate<String, String> kafka;

    public PlayerSnapshotMessageClient(KafkaTemplate<String, String> kafka) {
        this.kafka = kafka;
    }

    public void sendSnapshot(String playerId, String worldId) {
        kafka.send("test", worldId + ":" + playerId);
    }
}
