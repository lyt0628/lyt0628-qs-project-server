package top.kzre.negame.world.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "qs.physic")
public class WorldConfig {
    private float gravity = 9.8f;        // 默认值
    private long timeStep = 50;          // 毫秒
    private int maxSubSteps = 5;
}