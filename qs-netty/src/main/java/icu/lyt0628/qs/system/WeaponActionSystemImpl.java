package icu.lyt0628.qs.system;

import icu.lyt0628.qs.client.spawn.GameEntityManager;
import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.domain.GameEntity;
import icu.lyt0628.qs.domain.character.domain.generic.GenericCharacterEquipment;
import icu.lyt0628.qs.domain.character.domain.generic.GenericCharacterModelHolder;
import icu.lyt0628.qs.domain.item.UseWeaponSkillStage;
import icu.lyt0628.qs.domain.item.Weapon;
import icu.lyt0628.qs.domain.item.weapon.WeaponSkillContextImpl;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;

/**
 * TODO 没必要的接口太多了, 明确是具体的东西不要使用接口
 * 武器行动的调用者
 */
@Service
public class WeaponActionSystemImpl implements WeaponActionSystem{
    /**
     * 从客户端发起的 weaponAction 请求
     */
    @Override
    public Mono<Void> useWeaponLightAttack(Entity client, String entityId, String[] targetIds, UseWeaponSkillStage stage){
        return Mono.fromRunnable(()->{
            GameEntityManager entityManager = client.getComponent(GameEntityManager.class);
            GameEntity entity = entityManager.getGameEntity(entityId);
            // 先判断以什么接口暴露 weapon(不要判断的话可以通过消息给出)
            GameObject go = entity.getGameObject();
            ///  GenericCharacter 形式装备武器
            if(go.containsComponent(GenericCharacterModelHolder.class)){
                GenericCharacterModelHolder modelHolder = go.getComponent(GenericCharacterModelHolder.class);
                GenericCharacterEquipment equipment = modelHolder.getCharacterModel().getEquipment();
                Weapon weapon = equipment.getWeapon();
                if(weapon != null){
                    List<GameEntity> targets = Arrays.stream(targetIds).map(entityManager::getGameEntity).toList();
                    WeaponSkillContextImpl weaponAttackContext = new WeaponSkillContextImpl(
                            targets, UseWeaponSkillStage.TRIGGER
                    );
                    weapon.lightAttack(weaponAttackContext);
                }
            }
        });
    }
}
