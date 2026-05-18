package top.kzre.negame.game.player.service;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.negame.game.player.util.PlayerWeaponSkillUtils;

/**
 * 玩家武器技能服务：提供命令式 + 响应式的攻击操作。
 * 所有实际逻辑委托给 {@link PlayerWeaponSkillUtils} 工具类。
 */
@Service
public class PlayerWeaponSkillService {

    /**
     * 轻攻击。
     */
    public Mono<Void> lightAttack(Entity client) {
        return Mono.fromRunnable(() ->
                PlayerWeaponSkillUtils.lightAttack(client)
        );
    }

    /**
     * 重攻击。
     */
    public Mono<Void> heavyAttack(Entity client) {
        return Mono.fromRunnable(() ->
                PlayerWeaponSkillUtils.heavyAttack(client)
        );
    }
}