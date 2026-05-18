package icu.lyt0628.qs.core.domain.util;

import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.qs.api.dto.TransformSyncEventDto;
import icu.lyt0628.qs.api.event_ack.GameEventFacade;
import icu.lyt0628.qs.api.events.TransformSyncEvent;
import icu.lyt0628.qs.core.domain.GameEntity;
import icu.lyt0628.qs.engine.GameWorld;
import icu.lyt0628.qs.engine.ObjectBehaviourBase;
import icu.lyt0628.qs.engine.Transform;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import top.kzre.negame.util.ClientEntityUtils;

/**
 * 把 移动信息同步到客户端的同步通信组件，
 * TODO 过时，使用 event进行通知，
 */
@Slf4j
@Component
@Scope("prototype")
public class MoveSyncSender extends ObjectBehaviourBase {

    private float elapsedTime; // 保证实体出现在正确的初始位置靠的是 spawnTask 的信息
    private String entityId;

//    private GameEventFacade eventFacade;
    private Transform transform;

    @Override
    public void start() {
        var go = getGameObject();
//        eventFacade = ClientEntityUtils.getEventFacade(go);
        GameEntity entity = go.requireComponent(GameEntity.class);
        entityId = entity.getEntityId();
        transform = go.getTransform();
    }

    @Override
    public void update() {
        var go = getGameObject();
        GameWorld world = go.getWorld();
        elapsedTime += world.getDeltaTime();
        if(elapsedTime > 2.0f){

            elapsedTime = 0;
            Vector3 pos = transform.getPosition();
            Quaternion rot = transform.getRotation();
            log.info("entityId={},elapsedTime={}, position={},rotation={}",entityId, elapsedTime, pos, rot);
//            eventFacade.send(Mono.just(new TransformSyncEvent(new TransformSyncEventDto(entityId,
//                    pos.getX(), pos.getY(), pos.getZ(),
//                    rot.getX(), rot.getY(), rot.getZ(), rot.getW())))).subscribe();
        }
    }
}