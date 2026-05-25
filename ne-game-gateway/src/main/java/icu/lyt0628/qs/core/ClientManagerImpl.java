package icu.lyt0628.qs.core;

import icu.lyt0628.qs.constant.BeanNames;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service(BeanNames.CLIENT_MANAGER)
public class ClientManagerImpl implements ClientManager {

    private final ConcurrentHashMap<String, Entity> clientMap = new ConcurrentHashMap<>();

    @Override
    public void registerClient(Entity client) {
        client.start();
        clientMap.put(client.getId(), client);
    }

    @Override
    public void unregisterClient(String key) {
        var cli = clientMap.remove(key);
        if (cli != null) {
            cli.destroy();
        }
    }

    @Override
    public void unregisterClient(Entity client) {
        unregisterClient(client.getId());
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
    public Optional<Entity> findClient(String id) {
        if (clientMap.containsKey(id)) {
            return Optional.of(clientMap.get(id));
        }
        return Optional.empty();
    }

}
