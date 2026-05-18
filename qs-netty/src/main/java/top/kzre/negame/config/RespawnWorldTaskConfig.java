package top.kzre.negame.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;
import top.kzre.negame.abstraction.util.EntityTaskCoordinatorFactory;
import top.kzre.negame.abstraction.util.progress.ParallelTaskCoordinator;

/**
 *
 * 重置大世界任务。一般在玩家死亡后执行。
 * 分两个类型进行。
 * 1. 同步的操作，直接事件驱动。
 * 2. 异步的操作, 由于需要等待，需要直接调用方法。
 */
@Configuration
public class RespawnWorldTaskConfig {

    @Bean("respawnWorldTaskCoordinator")
    public EntityTaskCoordinatorFactory respawnWorldTaskCoordinator() {
        return entity -> {
            return new ParallelTaskCoordinator();
        };
    }
}
