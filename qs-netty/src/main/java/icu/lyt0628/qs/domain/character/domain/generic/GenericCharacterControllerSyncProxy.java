package icu.lyt0628.qs.domain.character.domain.generic;

import icu.lyt0628.physics.api.math.Vector2;
import icu.lyt0628.qs.api.dto.GenericCharacterViewAction;
import icu.lyt0628.qs.api.dto.GenericCharacterViewActionEventDto;
import icu.lyt0628.qs.api.event_ack.GameEventFacade;
import icu.lyt0628.qs.api.events.GenericCharacterViewActionEvent;
import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.core.world.components.ObjectBehaviourBase;
import icu.lyt0628.qs.domain.GameEntity;
import icu.lyt0628.qs.util.ClientEntityUtils;
import reactor.core.publisher.Mono;

/**
 * 只有上层实体对象才使用 同步代理
 */
public class GenericCharacterControllerSyncProxy extends ObjectBehaviourBase
    implements GenericCharacterController{

    private final GenericCharacterController target;
    private GameEntity entity;
    private GameEventFacade eventFacade;
    // 只有死亡之类的重要行动才需要服务器把关

    public GenericCharacterControllerSyncProxy(GenericCharacterController target) {
        this.target = target;
    }

    @Override
    public void start() {
        GameObject go = getGameObject();
        eventFacade = ClientEntityUtils.getEventFacade(go);
        entity = go.getComponent(GameEntity.class);
        // TODO 同样作为组件的依赖，最好还是在生命周期获取。而不是构造器
    }

    @Override
    public void hit(Vector2 direction, float speed, float impactTime, float stopTime) {
        target.hit(direction, speed, impactTime, stopTime);
    }

    @Override
    public void setMoveDirection(Vector2 direction) {
        // TODO 移动是由客户端决定的表现，不需要往客户端同步

        target.setMoveDirection(direction);
    }

    @Override
    public void dodge(Vector2 direction) {
        target.dodge(direction);
    }

    @Override
    public void die() {
        if(target.isDead()){
            return;
        }

        target.die();

        // 因为状态可能会推迟改变，所以必须直接发送消息
        var data = new GenericCharacterViewActionEventDto();
        data.setEntityId(entity.getEntityId());
        data.setAction(GenericCharacterViewAction.SET_DEAD);
        data.setDead(true);
        eventFacade.request(Mono.just(new GenericCharacterViewActionEvent(data))).subscribe();
    }

    @Override
    public boolean isDead() {
        return target.isDead();
    }

    @Override
    public void beginExternalControl() {
        target.beginExternalControl();
    }

    @Override
    public void endExternalControl() {
        target.endExternalControl();
    }
}
