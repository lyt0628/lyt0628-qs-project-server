package top.kzre.negame.game.player.service;

import icu.lyt0628.qs.core.service.player.PlayerCharacterService;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import top.kzre.negame.abstraction.auth.PlayerLogupEventSource;
import top.kzre.negame.game.player.constant.Constants;

@Slf4j
@Service
public class NewPlayerResourceInitializer {

    private final PlayerLogupEventSource logupEventSource;
    private final PlayerCharacterService playerCharacterService;

    public NewPlayerResourceInitializer(PlayerLogupEventSource logupEventSource,
                                        PlayerCharacterService playerCharacterService) {
        this.logupEventSource = logupEventSource;
        this.playerCharacterService = playerCharacterService;
    }

    @PostConstruct
    public void init() {
        log.info("NewPlayerResourceInitializer：开始监听注册事件，默认角色ID={}", Constants.INIT_CHARACTER_ID);
        logupEventSource.logupEvents()
                .flatMap(event -> {
                    String playerId = event.playerId();
                    // 使用 getOrCreate 保证角色数据存在，不会因重复创建而报错
                    return playerCharacterService.getOrCreatePlayerCharacter(playerId,  Constants.INIT_CHARACTER_ID)
                            .doOnSuccess(pc -> log.info("默认角色创建成功: playerId={}, characterId={}", playerId,  Constants.INIT_CHARACTER_ID))
                            .doOnError(err -> log.warn("默认角色创建失败，将在进入世界时补救: playerId={}", playerId, err))
                            .onErrorComplete(); // 出错不中断后续事件处理
                })
                .subscribe();
    }
}