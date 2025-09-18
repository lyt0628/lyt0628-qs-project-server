package icu.lyt0628.qs.global;

import icu.lyt0628.qs.common.ecs.Entity;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.concurrent.ConcurrentHashMap;

@Service
public class ClientManagerImpl implements ClientManager {

    private final ConcurrentHashMap<String, Entity> clientMap = new ConcurrentHashMap<>();

    @Override
    public void registerClient(Entity client) {
        client.start();
        clientMap.put(client.getID(), client);
    }

    @Override
    public void unregisterClient(String key) {
        var cli = clientMap.remove(key);
        cli.destroy();
    }

    @Override
    public void unregisterClient(Entity client) {
        unregisterClient(client.getID());
    }

    @Override
    public Mono<Entity> getReactively(String key) {
        return Mono.justOrEmpty(clientMap.get(key));
    }

    @Override
    public Entity get(String key) {
        return clientMap.get(key);
    }

    @Override
    public Flux<Entity> getAllReactively() {
        return Flux.fromIterable(clientMap.values());
    }


}
