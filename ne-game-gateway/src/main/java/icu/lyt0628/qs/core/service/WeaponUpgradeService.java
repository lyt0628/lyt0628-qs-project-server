package icu.lyt0628.qs.core.service;

import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;

import java.util.Map;

public interface WeaponUpgradeService {
    /**
     * 升级武器
     */
    Mono<Void> upgradeWeapon(Entity client, String weaponId, Map<String, Integer> materials);
}
