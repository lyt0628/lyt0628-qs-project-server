package top.kzre.negame.net.combat.config;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import top.kzre.neframework.network.MessageMapperRegistry;
import top.kzre.negame.net.combat.DamageMessageSender;
import top.kzre.negame.net.util.SimpleProtoOutMessageMapper;

@Configuration
public class CombatModuleMessageMapperConfig {
    private final MessageMapperRegistry registry;

    // 构造器注入
    public CombatModuleMessageMapperConfig(MessageMapperRegistry registry, DamageMessageSender damageMessageSender) {
        this.registry = registry;

    }

    @PostConstruct
    public void registerMappers() {
        registry.register(DamageMessageSender.DAMAGE_RESULT_PATH, SimpleProtoOutMessageMapper.instance);
    }
}
