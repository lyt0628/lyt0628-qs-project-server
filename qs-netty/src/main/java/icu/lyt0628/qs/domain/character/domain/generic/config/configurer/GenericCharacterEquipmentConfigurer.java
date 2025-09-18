package icu.lyt0628.qs.domain.character.domain.generic.config.configurer;

import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.domain.item.Weapon;
import reactor.core.publisher.Mono;

import java.util.function.Function;

public interface GenericCharacterEquipmentConfigurer {

    /**
     * 客户端是因为 Unity 掌控 组件的构建，我们才使用 Func 的，
     * 但服务器的组件模式 允许后置添加，因此提供组件实例比较合适，由工厂来负责装配
     * 组件
     *
     * 但是 有角色工厂这种东西，因为武器什么的，也必须是不同实例，也得是工厂
     */
    GenericCharacterEquipmentConfigurer weapon(Function<GameObject, Mono<Weapon>> weapon);
}
