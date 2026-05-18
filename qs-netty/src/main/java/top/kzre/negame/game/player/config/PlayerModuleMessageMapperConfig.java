package top.kzre.negame.game.player.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.statemachine.config.EnableStateMachine;
import top.kzre.neframework.network.MessageMapperRegistry;

@EnableStateMachine
@Configuration
public class PlayerModuleMessageMapperConfig {
    private final MessageMapperRegistry registry;

    public PlayerModuleMessageMapperConfig(MessageMapperRegistry registry) {
        this.registry = registry;
    }
}
