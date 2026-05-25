package icu.lyt0628.qs.core.system;

import icu.lyt0628.qs.core.domain.GameEntity;
import icu.lyt0628.qs.core.domain.character.generic.GenericCharacter;
import icu.lyt0628.qs.core.domain.character.generic.GenericCharacterEquipment;
import icu.lyt0628.qs.core.domain.item.UseWeaponSkillStage;
import icu.lyt0628.qs.core.domain.item.Weapon;
import icu.lyt0628.qs.core.domain.item.WeaponSkillContextImpl;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.neframework.engine.GameObject;
import top.kzre.negame.world.spawn.EntityManager;

import java.util.Arrays;
import java.util.List;

/**
 * TODO 没必要的接口太多了, 明确是具体的东西不要使用接口
 * 武器行动的调用者
 */
@Service
public class WeaponActionSystemImpl implements WeaponActionSystem {
    /**
     * 从客户端发起的 weaponAction 请求
     */
    @Override
    public Mono<Void> useWeaponLightAttack(Entity client, String entityId, String[] targetIds, UseWeaponSkillStage stage) {
        return Mono.fromRunnable(() -> {
            EntityManager entityManager = client.requireComponent(EntityManager.class);
            GameEntity entity = entityManager.getGameEntity(entityId);
            // 先判断以什么接口暴露 weapon(不要判断的话可以通过消息给出)
            GameObject go = entity.getGameObject();
            ///  GenericCharacter 形式装备武器
            if (go.containsComponent(GenericCharacter.class)) {
                GenericCharacter character = go.requireComponent(GenericCharacter.class);
                GenericCharacterEquipment equipment = character.getModel().getEquipment();
                Weapon weapon = equipment.getWeapon();
                if (weapon != null) {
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
