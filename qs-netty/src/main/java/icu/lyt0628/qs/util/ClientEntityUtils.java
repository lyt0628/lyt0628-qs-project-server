package icu.lyt0628.qs.util;

import icu.lyt0628.qs.api.event_ack.GameEventFacade;
import icu.lyt0628.qs.client.util.ClientGameEventFacadeHolder;
import icu.lyt0628.qs.client.util.ClientWorldHolder;
import icu.lyt0628.qs.client.util.MessagerHolder;
import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.core.world.GameWorld;
import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.domain.player.PlayerComp;
import icu.lyt0628.qs.domain.story.StoryRuntime;
import icu.lyt0628.qs.domain.util.ClientHolder;
import icu.lyt0628.qs.util.messager.Messager;

public class ClientEntityUtils {
    public static GameEventFacade getEventFacade(Entity client){
        ClientGameEventFacadeHolder eventFacadeHolder = client.getComponent(ClientGameEventFacadeHolder.class);
        return eventFacadeHolder.getFacade();
    }

    public static GameWorld getWorld(Entity client){
        // TODO 这些简单holder 都不要用接口
        ClientWorldHolder worldHolder = client.getComponent(ClientWorldHolder.class);
        return worldHolder.getWorld();
    }
    public static StoryRuntime getStoryRuntime(Entity client) {
        StoryRuntime runtime;
        if (client.containsComponent(StoryRuntime.class)) {
            runtime = client.getComponent(StoryRuntime.class);
        }else {
            runtime = new StoryRuntime();
            client.addComponent(runtime);
        }
        return runtime;
    }

    public static GameEventFacade getEventFacade(GameObject go){

        ClientHolder clientHolder = go.getComponent(ClientHolder.class);
        Entity client = clientHolder.getClient();
        ClientGameEventFacadeHolder eventFacadeHolder = client.getComponent(ClientGameEventFacadeHolder.class);
        return eventFacadeHolder.getFacade();
    }

    /**
     * 获取当前登录的玩家id，如果没有登入玩家返回null
     */
    public static String getPlayerId(Entity client){
        if(client == null){
            return null;
        }
        if(!client.containsComponent(PlayerComp.class)){
            return null;
        }
        PlayerComp player = client.getComponent(PlayerComp.class);

        return player.getPlayerId();
    }

    public static Messager getMessager(Entity client){
        if(client == null){
            return null;
        }
        if(!client.containsComponent(MessagerHolder.class)){
            return null;
        }
        MessagerHolder holder = client.getComponent(MessagerHolder.class);
        return holder.getMessager();
    }
}
