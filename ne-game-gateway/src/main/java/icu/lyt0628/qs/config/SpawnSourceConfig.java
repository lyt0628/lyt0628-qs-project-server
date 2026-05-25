package icu.lyt0628.qs.config;

import icu.lyt0628.qs.core.service.entity.EntityService;
import icu.lyt0628.qs.repo.SpawnConfigRepo;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import top.kzre.negame.world.spawn.SpawnConfigSpawnSource;
import top.kzre.negame.world.spawn.SpawnSource;

@Configuration
public class SpawnSourceConfig {

    @Bean
    public SpawnSource monsterSpawnSource(SpawnConfigRepo configRepo,
                                          EntityService entityService) {
//        LayeredSpawnSource layeredSpawnSource = new LayeredSpawnSource(); // TODO 后续可以层化默认配置

        return new SpawnConfigSpawnSource("monster", configRepo, entityService);
    }
}
