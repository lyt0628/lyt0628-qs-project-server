package icu.lyt0628.qs.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "qs.jbullet")
@Data
public class JBulletConfig {
    int maxSubSteps;
}
