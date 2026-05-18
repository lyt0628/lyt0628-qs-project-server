package icu.lyt0628.qs.core.service;

import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;

import java.util.Map;

public interface ArmorUpgradeService {

    /**
     * 升级武器
     */
    Mono<Void> upgradeArmor(Entity client, String armorId, Map<String, Integer> materials);
}
