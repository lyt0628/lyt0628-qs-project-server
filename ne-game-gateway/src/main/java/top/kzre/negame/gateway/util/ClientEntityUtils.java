package top.kzre.negame.gateway.util;

import icu.lyt0628.qs.api.event_ack.GameEventFacade;
import icu.lyt0628.qs.core.client.ClientGameEventFacadeHolder;
import top.kzre.negame.world.component.GameWorldHolder;
import top.kzre.negame.world.component.MessagerHolder;
import icu.lyt0628.qs.core.domain.story.StoryRuntime;
import icu.lyt0628.qs.core.util.messager.Messager;
import top.kzre.neframework.engine.GameObject;
import top.kzre.neframework.engine.GameWorld;
import reactor.core.publisher.Flux;
import top.kzre.neframework.core.Entity;
import top.kzre.negame.abstraction.player.Player;
import top.kzre.negame.game.player.component.PlayerSessionComponent;

import java.util.Optional;

public class ClientEntityUtils {
    @Deprecated
    public static GameEventFacade getEventFacade(Entity client){
        ClientGameEventFacadeHolder eventFacadeHolder = client.requireComponent(ClientGameEventFacadeHolder.class);
        return eventFacadeHolder.getFacade();
    }


    public static GameWorld getWorld(Entity client){
        // TODO 这些简单holder 都不要用接口
        GameWorldHolder worldHolder = client.requireComponent(GameWorldHolder.class);
        return worldHolder.getWorld();
    }





    public static StoryRuntime getStoryRuntime(Entity client) {
        StoryRuntime runtime;
        if (client.containsComponent(StoryRuntime.class)) {
            runtime = client.requireComponent(StoryRuntime.class);
        }else {
            runtime = new StoryRuntime();
            client.addComponent(runtime);
        }
        return runtime;
    }


    @Deprecated
    public static GameEventFacade getEventFacade(GameObject go){
        Flux<Object> just = Flux.just();

        throw new IllegalStateException();
//        ClientHolder clientHolder = go.requireComponent(ClientHolder.class);
//        Entity client = clientHolder.getClient();
//        ClientGameEventFacadeHolder eventFacadeHolder = client.requireComponent(ClientGameEventFacadeHolder.class);
//        return eventFacadeHolder.getFacade();
    }


    public static Optional<GameWorld> findWorld(Entity client){
        return client.findComponent(GameWorldHolder.class)
                .flatMap(holder->Optional.ofNullable(holder.getWorld()));
    }



    public static Optional<String> findPlayerId(Entity client){
        if(client == null){
            return Optional.empty();
        }
        if(!client.containsComponent(PlayerSessionComponent.class)){
            return Optional.empty();
        }
       return client.findComponent(PlayerSessionComponent.class)
               .flatMap(PlayerSessionComponent::player)
               .map(Player::getPlayerId);
    }


    public static Messager getMessager(Entity client){
        if(client == null){
            return null;
        }
        if(!client.containsComponent(MessagerHolder.class)){
            return null;
        }
        MessagerHolder holder = client.requireComponent(MessagerHolder.class);
        return holder.getMessager();
    }
}
