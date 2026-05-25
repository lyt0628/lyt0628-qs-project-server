package top.kzre.negame.world.mq;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class TestListener {
    @KafkaListener(topics = "test")
    public void onTestTopicMessage(String worldPlayer) {
        log.info("receive test topic message={}", worldPlayer);
    }
}
