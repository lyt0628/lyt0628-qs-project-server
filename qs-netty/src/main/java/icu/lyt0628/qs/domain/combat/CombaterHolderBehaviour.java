package icu.lyt0628.qs.domain.combat;

import icu.lyt0628.qs.api.events.CombaterSyncEvent;
import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.core.world.components.ObjectBehaviourBase;
import icu.lyt0628.qs.domain.GameEntity;
import icu.lyt0628.qs.util.ClientEntityUtils;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/**
 * Holder 同时需要维持消息
 */
@Slf4j
@Component
@Scope("prototype")
public class CombaterHolderBehaviour extends ObjectBehaviourBase
    implements CombaterHolder {
    private final CompositeCombatListener listener = new CompositeCombatListener();
    private GameObject go;
    private String entityId;
    @Override
    public void start() {
        go = getGameObject();
        GameEntity entity = go.getComponent(GameEntity.class);
        entityId = entity.getEntityId();


    }

    /**
     * 战斗者的核心数据
     */
    @Getter
    private Combater combater = new CombaterImpl(5, 1, 0, 0,
            0, 0, 5, 1);

    public void setCombater(Combater combater){
        var old = this.combater;
        this.combater = combater;
        // 因为通知对象是有限的，服务器没有向客户端UI那种 远程客户
        // 通过 接口提供更好
        listener.onCombaterStatusChanged(old, this.combater);
        // 向客户端同步数据，
        if(go != null){
            var eventFacade = ClientEntityUtils.getEventFacade(go);
            eventFacade.request(Mono.just(CombaterSyncEvent.create(entityId, combater))).subscribe();
        }

    }



    @Override
    public void addCombaterListener(CombaterListener listener) {
        this.listener.register(listener);
    }

    @Override
    public void removeCombaterListener(CombaterListener listener) {
        this.listener.unregister(listener);
    }



}
