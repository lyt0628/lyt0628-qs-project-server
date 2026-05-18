package icu.lyt0628.qs.core.system;

import icu.lyt0628.qs.core.client.spawn.SpawnService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;

@Service
public class WorldSystemImpl implements WorldSystem{
    @Override
    public Mono<Void> resetWorld(Entity client) {
        SpawnService spawnService = client.requireComponent(SpawnService.class);

        spawnService.reset();
        // TODO 发布重置消息，尽量在system 中发布消息，这样子逻辑比较清晰

        return spawnService.flush();
    }
}