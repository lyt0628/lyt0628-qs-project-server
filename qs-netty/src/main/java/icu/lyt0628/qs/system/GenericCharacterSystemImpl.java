package icu.lyt0628.qs.system;

import icu.lyt0628.qs.client.spawn.GameEntityManager;
import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.domain.GameEntity;
import icu.lyt0628.qs.domain.character.domain.generic.GenericCharacterEquipment;
import icu.lyt0628.qs.domain.character.domain.generic.GenericCharacterModel;
import icu.lyt0628.qs.domain.character.domain.generic.GenericCharacterModelHolder;
import icu.lyt0628.qs.domain.item.UseWeaponSkillStage;
import icu.lyt0628.qs.domain.item.Weapon;
import icu.lyt0628.qs.domain.item.weapon.WeaponSkillContextImpl;
import icu.lyt0628.qs.system.generic_character.GenericCharacterActionResult;
import icu.lyt0628.qs.system.generic_character.GenericCharacterActionResultImpl;
import icu.lyt0628.qs.system.generic_character.GenericCharacterActionResultType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.ArrayList;

@Slf4j
@Service
public class GenericCharacterSystemImpl implements GenericCharacterSystem {
    @Override
    public Mono<GenericCharacterActionResult> useWeaponLightAttack(Entity client, String entityId, String[] targets, UseWeaponSkillStage stage) {
        return Mono.fromCallable(()->{
            // 受伤后使自己死亡
//            GameObject go = chara.getGameObject();
//            GenericCharacterViewFacadeSyncProxyX characterView = go.getComponent(GenericCharacterViewFacadeSyncProxyX.class);
//            characterView.setDead(true);

            GameEntityManager entityMgr = client.getComponent(GameEntityManager.class);
            var chara = entityMgr.getGameEntity(entityId);
            // 使用武器技能
            GenericCharacterModelHolder modelHolder = chara.getGameObject().getComponent(GenericCharacterModelHolder.class);
            GenericCharacterEquipment equipment = modelHolder.getCharacterModel().getEquipment();
            Weapon weapon = equipment.getWeapon();
            if(weapon == null){ // 如果没有装备武器没法使用武器技能 TODO: 空手制作为一个 Empty
                return new GenericCharacterActionResultImpl(GenericCharacterActionResultType.FAILED);
            }
            var aims = new ArrayList<GameEntity>();
            for (String target : targets) {
                aims.add(entityMgr.getGameEntity(target));
            }
            WeaponSkillContextImpl weaponUseContext = new WeaponSkillContextImpl(aims, stage);
            weapon.lightAttack(weaponUseContext);


            return (GenericCharacterActionResult)new GenericCharacterActionResultImpl(GenericCharacterActionResultType.SUCCESS);
        }).onErrorResume((e->{

            log.error(e.getMessage());
            GenericCharacterActionResult ret = new GenericCharacterActionResultImpl(GenericCharacterActionResultType.FAILED);
            return Mono.just(ret);
        }));
    }



    /**
     * 卸装角色武器
     */
    @Override
    public Mono<Void> unequipWeapon(Entity client, String entityId){
        return Mono.fromRunnable(()->{
            GameEntityManager entityManager = client.getComponent(GameEntityManager.class);
            GameEntity entity = entityManager.getGameEntity(entityId);
            var go = entity.getGameObject();

            doUnequipWeapon(go);
        });
    }

    /**
     * 卸装角色武器
     */
    @Override
    public Mono<Void> unequipWeapon(GameObject go){
        return Mono.fromRunnable(()-> doUnequipWeapon(go));
    }


    private static void doUnequipWeapon(GameObject go) {
        GenericCharacterModelHolder modelHolder = go.getComponent(GenericCharacterModelHolder.class);
        GenericCharacterModel characterModel = modelHolder.getCharacterModel();
        GenericCharacterEquipment equipment = characterModel.getEquipment();
        Weapon weapon = equipment.getWeapon();


        if(weapon != null){
            weapon.unequip();
            equipment.setWeapon(null);
        }
    }
}
