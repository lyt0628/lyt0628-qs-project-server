package top.kzre.negame.world.config;


import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Setter
@Getter
@Component
@ConfigurationProperties(prefix = "qs.physic")
public class WorldConfig {
    private float gravity;
    private long timeStep;
    private int maxSubSteps;
}
