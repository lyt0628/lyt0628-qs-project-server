package top.kzre.negame.world.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "world.aoi")
public class AoiConfig {
    /**
     * 玩家的 AOI 半径（单位：世界单位，如米）
     */
    private float radius = 100f;
    /**
     * 是否启用 AOI 过滤（false 则全量广播）
     */
    private boolean enabled = true;

    private long intervalMs = 200;   // 新增，默认 200ms
}