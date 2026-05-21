package icu.lyt0628.qs.core.domain.agent;

import icu.lyt0628.physics.api.math.Vector2Impl;
import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.math.Vector3Impl;
import icu.lyt0628.qs.core.domain.GameEntity;
import icu.lyt0628.qs.core.domain.agent.actions.GenericCharacterMoveAction;
import icu.lyt0628.qs.core.domain.character.generic.GenericCharacter;
import icu.lyt0628.qs.core.domain.item.Weapon;
import icu.lyt0628.qs.core.domain.item.WeaponFactoryFacade;
import top.kzre.neframework.engine.GameObject;
import top.kzre.neframework.engine.ObjectBehaviourBase;
import lombok.extern.slf4j.Slf4j;
import top.kzre.negame.abstraction.player.PlayerSession;

import java.util.HashMap;
import java.util.concurrent.CompletableFuture;

/**
 * 准备了沙河环境的 组件，子类沙盒，
 * 用于游戏ai控制
 */
@Slf4j
public abstract class GenericAgentControllerModule extends ObjectBehaviourBase {
    private final WeaponFactoryFacade weaponFactoryFacade;
    private final PlayerSession playerData;
    private GenericAgent agent;


    private HashMap<String, Weapon> weaponMap;

    protected GenericAgentControllerModule(WeaponFactoryFacade weaponFactoryFacade, PlayerSession playerData) {
        this.weaponFactoryFacade = weaponFactoryFacade;
        this.playerData = playerData;
    }
    public abstract CompletableFuture<Void> initialize();


    private HashMap<String, Weapon> getWeaponMap(){
        if(weaponMap == null){
            weaponMap = new HashMap<>();
        }
        return weaponMap;
    }

    public GenericAgent getAgent(){
        if(agent == null){
            GameObject go = getGameObject();
            agent = go.requireComponent(GenericAgentBehaviour.class);
        }
        return agent;
    }

    public void addGenericCharacterMoveAction(float x, float z){
        GameObject go = getGameObject();
        if(!go.containsComponent(GenericAgentBehaviour.class)){
            return;
        }
        GenericCharacter controller = go.requireComponent(GenericCharacter.class);
        GenericCharacterMoveAction moveAction = new GenericCharacterMoveAction(controller, new Vector2Impl(x, z));

        GenericAgentBrain brain = agent.getBrain();
        brain.addAction(moveAction);
    }

    /**
     * 我们约定，命名为 direction 的时候表示没有 归一化， 命名为 dir 的时候有归一化
     */
    public Vector3  direction2Player(){

//        GameObject playerCharacter = playerData.getCharacter();
//        if(playerCharacter == null){
//            return Vector3Impl.zero;
//        }
//
//        GameObject go = getGameObject();
//
//        Vector3 playerPos = playerCharacter.getTransform().getPosition();
//        Vector3 pos = go.getTransform().getPosition();
//
//        return playerPos.sub(pos);
        return Vector3Impl.zero;
    }

    public void genericCharacterLightAttack(){
        GameObject go = getGameObject();
        if(go.containsComponent(GenericCharacter.class)){
            GenericCharacter controller = go.requireComponent(GenericCharacter.class);

//            controller.lightAttack();
        }
    }

    public CompletableFuture<Void> createWeapon(String weaponId){
        HashMap<String, Weapon> weapons = getWeaponMap();
        if(weapons.containsKey(weaponId)){
            return CompletableFuture.completedFuture(null);
        }
        GameObject go = getGameObject();
        return weaponFactoryFacade.getWeaponInstance(weaponId, go).toFuture()
                .thenAccept((weapon)->{
                    weapons.put(weaponId, weapon);
                });
    }

    public void equipWeapon(String weaponId){
        if(!weaponMap.containsKey(weaponId)){
            GameObject go = getGameObject();
            GameEntity entity = go.requireComponent(GameEntity.class);
            log.warn("Try to equip unknown weapon. entityId={}, weaponId={}.", entity.getEntityId(), weaponId);
            return;
        }
        GameObject go = getGameObject();
        if(go.containsComponent(GenericCharacter.class)){
            GenericCharacter genericCharacter = go.requireComponent(GenericCharacter.class);

            Weapon weapon = weaponMap.get(weaponId);
            genericCharacter.equipWeaponForce(weapon);
            log.info("equip weapon. weaponId={}, weapon={}", weaponId, weapon);
        }
    }

    @Override
    public void onDestroy() {
        // 释放所有武器
        if(weaponMap == null || weaponMap.isEmpty()){
            return;
        }
        weaponMap.forEach((k, v)->{
            v.dispose();
        });
    }
}
