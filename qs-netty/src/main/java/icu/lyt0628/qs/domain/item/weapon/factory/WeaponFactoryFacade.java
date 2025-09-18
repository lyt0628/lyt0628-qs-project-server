package icu.lyt0628.qs.domain.item.weapon.factory;

import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.domain.item.Weapon;
import reactor.core.publisher.Mono;

/**
 * 一些武器的门面方法，注意只会操作 武器实例
 */
public interface WeaponFactoryFacade {
    /**
     * 根据数据库 数据 重建武器
     */
    Mono<Weapon> getWeaponInstance(String weaponId, GameObject go);

    /**
     * 创建武器实例， 同时记录到数据库中
     * 我们使用的id 都是自己生成的id， 不使用数据库id
     */
    Mono<Weapon> createWeaponInstance(String weaponId, GameObject go);

    /**
     * 销毁武器实例， 当玩家丢弃物品的时候删除对应实体数据
     */
    Mono<Void> destroyWeaponInstance(String weaponId);
}
