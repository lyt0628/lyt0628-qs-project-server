package top.kzre.negame.net.character.config;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import top.kzre.neframework.network.MessageMapperRegistry;

import top.kzre.negame.net.character.DeadEventSender;
import top.kzre.negame.net.util.SimpleProtoOutMessageMapper;

@Configuration
public class CharacterModuleMessageMapperConfig {
    private final MessageMapperRegistry registry;

    public CharacterModuleMessageMapperConfig(MessageMapperRegistry registry) {
        this.registry = registry;
    }

    @PostConstruct
    public void registerMappers() {
        registry.register(DeadEventSender.DEAD_EVENT_PATH, SimpleProtoOutMessageMapper.instance);
    }
}
