package icu.lyt0628.qs.core.domain.character.generic;

import icu.lyt0628.physics.api.math.Vector2;
import icu.lyt0628.physics.api.math.Vector2Interface;
import icu.lyt0628.qs.core.domain.character.support.CharacterDodgeView;
import icu.lyt0628.qs.core.domain.character.support.CharacterHitView;
import icu.lyt0628.qs.core.domain.character.support.CharacterLocomotionView;
import icu.lyt0628.qs.core.domain.character.support.CharacterStateMachineHolder;
import icu.lyt0628.qs.core.domain.item.Armor;
import icu.lyt0628.qs.core.domain.item.Weapon;
import lombok.Getter;
import org.springframework.context.annotation.Scope;
import org.springframework.statemachine.StateMachine;
import org.springframework.stereotype.Component;
import top.kzre.neframework.engine.GameObject;
import top.kzre.neframework.engine.ObjectBehaviourBase;

@Component
@Scope("prototype")
public final class GenericCharacterBehaviour extends ObjectBehaviourBase implements GenericCharacter {

    private static final float SPEED_FACTOR = 5.7f;
    @Getter
    private GenericCharacterModel model;
    private GenericCharacterView view;
    private GenericCharacterClientView clientView;

    public void construct(GenericCharacterModel model) {
        this.model = model;
    }

    @Override
    public void start() {
        GameObject go = getGameObject();
        CharacterStateMachineHolder smHolder = go.requireComponent(CharacterStateMachineHolder.class);
        StateMachine<String, String> stateMachine = smHolder.getStateMachine();
        this.view = new GenericCharacterView(stateMachine,
                go.requireComponent(CharacterLocomotionView.class),
                go.requireComponent(CharacterDodgeView.class),
                go.requireComponent(CharacterHitView.class),
                this.model);
        this.clientView = new GenericCharacterClientView(this.model, go);
        // 添加对model 的监听器，对客户端关键状态进行同步
    }

    @Override
    public boolean equipWeapon(Weapon weapon) {
        GenericCharacterEquipment equipment = model.getEquipment();
        if (equipment.getWeapon() == weapon) {
            return false;
        }

        if (weapon.equip()) { // TODO 思考 这个equip 除了僵直以外还有什么用
            equipment.setWeapon(weapon);

            return true;
        } else {
            return false;
        }
    }

    @Override
    public void equipWeaponForce(Weapon weapon) {
        GenericCharacterEquipment equipment = model.getEquipment();
        if (equipment.getWeapon() == weapon) {
            return;
        }

        equipment.setWeapon(weapon);
    }

    @Override
    public boolean equipArm(Armor armor) {
        return false;
    }

    @Override
    public void hit(Vector2Interface direction, float speed, float impactTime, float stopTime) {
        view.setHitImpactDirection(direction);
        view.setHitImpactSpeed(speed);
        view.setHitImpactTime(impactTime);
        view.setHitStopTime(stopTime);
        view.hit();
    }

    @Override
    public void setMoveDirection(Vector2Interface moveDirection) {
        moveDirection = new Vector2(Math.clamp(moveDirection.getX(), -1, 1), Math.clamp(moveDirection.getY(), -1, 1));

        // 根据领域设置速度
        moveDirection = moveDirection.scale(SPEED_FACTOR);

        view.setMoveDirection(moveDirection);
    }

    @Override
    public void dodge(Vector2Interface direction) {
        view.setDodgeVelocity(direction);

        view.dodge();
    }

    @Override
    public void lightAttack() {

    }

    @Override
    public void heavyAttack() {

    }

    @Override
    public void die() {
        if (isDead()) {
            return;
        }
        model.setDead(true);
    }

    @Override
    public boolean isDead() {
        return model.isDead();
    }

    @Override
    public void beginExternalControl() {
        view.beginExternalControl();
    }

    @Override
    public void endExternalControl() {
        view.endExternalControl();
    }

    @Override
    public String getCharacterId() {
        if (model == null) {
            throw new RuntimeException();
        }
        return model.getCharacterId();
    }

    @Override
    public int getLevel() {
        if (model == null) {
            throw new RuntimeException();
        }
        return model.getLevel();
    }
}
