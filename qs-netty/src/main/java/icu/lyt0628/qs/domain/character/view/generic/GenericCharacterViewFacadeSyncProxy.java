package icu.lyt0628.qs.domain.character.view.generic;

import icu.lyt0628.physics.api.math.Vector2;
import icu.lyt0628.qs.api.dto.GenericCharacterViewAction;
import icu.lyt0628.qs.api.dto.GenericCharacterViewActionEventDto;
import icu.lyt0628.qs.api.event_ack.GameEventFacade;
import icu.lyt0628.qs.api.events.GenericCharacterViewActionEvent;
import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.core.world.components.ObjectBehaviourBase;
import icu.lyt0628.qs.domain.GameEntity;
import icu.lyt0628.qs.util.ClientEntityUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/**
 * 同步代理， 充当 System 终端

 */
@Slf4j
@Component
@Scope("prototype")
public class GenericCharacterViewFacadeSyncProxy extends ObjectBehaviourBase
        implements GenericCharacterViewFacade {

    private GenericCharacterViewFacadeBehaviour target;
    private GameEventFacade eventFacade;
    private String entityId;

    /// 没有产生依赖的情况下，不使用依赖注入
    ///
    @Override
    public void start() {
        GameObject go = getGameObject();
        target = go.getComponent(GenericCharacterViewFacadeBehaviour.class);

        eventFacade = ClientEntityUtils.getEventFacade(go);

        GameEntity entity = go.getComponent(GameEntity.class);
        entityId = entity.getEntityId();

    }

    @Override
    public void setMoveDirection(Vector2 moveDir) {
        boolean changed = target.getMoveDirection() != moveDir;
        if(changed){
            target.setMoveDirection(moveDir);
        }
        if(changed){
            var data = new GenericCharacterViewActionEventDto();
            data.setEntityId(entityId);
            data.setAction(GenericCharacterViewAction.SET_MOVE_DIRECTION);
            data.setMoveDirection(moveDir);
            eventFacade.request(Mono.just(new GenericCharacterViewActionEvent(data))).subscribe();
        }
    }

    @Override
    public void setDead(boolean b) {
        if(b == target.isDead()){
            return;
        }

        target.setDead(b);

        // 因为状态可能会推迟改变，所以必须直接发送消息
        var data = new GenericCharacterViewActionEventDto();
        data.setEntityId(entityId);
        data.setAction(GenericCharacterViewAction.SET_DEAD);
        data.setDead(b);
        eventFacade.request(Mono.just(new GenericCharacterViewActionEvent(data))).subscribe();
    }

    @Override
    public boolean isDead() {
        return target.isDead();
    }

    @Override
    public boolean isGrounded() {
        return target.isGrounded();
    }

    @Override
    public boolean dodgeViewP() {
        return target.dodgeViewP();
    }

    @Override
    public boolean isDodging() {
        return target.isDodging();
    }

    @Override
    public float getDodgeTime() {
        return target.getDodgeTime();
    }



    @Override
    public void dodge() {
        target.dodge();
    }

    @Override
    public void setDodgeVelocity(Vector2 rollDirection) {
        target.setDodgeVelocity(rollDirection);
    }


    @Override
    public void setDodgeTime(float dodgeTime) {
        target.setDodgeTime(dodgeTime);
    }

    @Override
    public void setDodgeStopTime(float stopTime) {
        target.setDodgeStopTime(stopTime);
    }

    @Override
    public void setHitImpactTime(float impactTime) {
        // TODO 同步到客户端
        target.setHitImpactTime(impactTime);
    }

    @Override
    public void setHitImpactDirection(Vector2 impactVelocity) {
        // TODO 同步到客户端
        target.setHitImpactDirection(impactVelocity);
    }

    @Override
    public void setHitImpactSpeed(float speed) {
        // TODO 同步到客户端
        target.setHitImpactSpeed(speed);
    }

    @Override
    public void setHitStopTime(float stopTime) {
        // TODO 同步到客户端
        target.setHitStopTime(stopTime);
    }

    @Override
    public void hit() {
        target.hit();
    }

    @Override
    public void beginExternalControl() {
        target.beginExternalControl();
    }

    @Override
    public void endExternalControl() {
        target.endExternalControl();
    }


    @Override
    public Vector2 getMoveDirection() {
        return target.getMoveDirection();
    }

}
