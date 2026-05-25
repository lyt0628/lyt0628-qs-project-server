package icu.lyt0628.qs.core.service;

import icu.lyt0628.qs.core.domain.item.Weapon;
import icu.lyt0628.qs.model.entity.GenericCharacter;
import reactor.core.publisher.Mono;
import top.kzre.neframework.engine.GameObject;

public interface GenericCharacterService {

    Mono<GenericCharacter> getGenericCharacterByEntityRid(String entityId);

    /**
     * 判断对象是否是 genericCharacter
     *
     * @param go
     * @return
     */
    boolean isGenericCharacter(GameObject go);

    /**
     * 获取角色装备的武器
     *
     * @param go
     * @return
     */
    Weapon getWeapon(GameObject go);
}
