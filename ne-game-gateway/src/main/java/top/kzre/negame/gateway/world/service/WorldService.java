package top.kzre.negame.gateway.world.service;

import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;

public interface WorldService {
    Mono<Void> enterWorld(Entity client);

}
