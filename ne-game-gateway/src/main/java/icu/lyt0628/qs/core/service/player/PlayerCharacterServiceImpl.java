package icu.lyt0628.qs.core.service.player;

import icu.lyt0628.qs.model.character.GenericCharacterEquipment;
import icu.lyt0628.qs.model.player.PlayerCharacter;
import icu.lyt0628.qs.repo.PlayerCharacterRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class PlayerCharacterServiceImpl implements PlayerCharacterService {

    private static final Logger log = LoggerFactory.getLogger(PlayerCharacterServiceImpl.class);
    private final PlayerCharacterRepo playerCharacterRepo;

    public PlayerCharacterServiceImpl(PlayerCharacterRepo playerCharacterRepo) {
        this.playerCharacterRepo = playerCharacterRepo;
    }

    @Override
    public Mono<PlayerCharacter> getPlayerCharacter(String playerId, String characterId) {
        log.debug("[Character] Fetching player character: playerId={}, characterId={}", playerId, characterId);
        return playerCharacterRepo.findByPlayerIdAndCharacterId(playerId, characterId)
                .doOnNext(pc -> log.debug("[Character] Found existing character: id={}", pc.getId()))
                .switchIfEmpty(Mono.error(new Exception("PlayerCharacter not found for playerId: "
                        + playerId + ", characterId: " + characterId)));
    }

    @Override
    public Mono<PlayerCharacter> getOrCreatePlayerCharacter(String playerId, String characterId) {
        log.debug("[Character] Get or create player character: playerId={}, characterId={}", playerId, characterId);
        return playerCharacterRepo.findByPlayerIdAndCharacterId(playerId, characterId)
                .switchIfEmpty(Mono.defer(() -> doCreatePlayerCharacter(playerId, characterId)));
    }

    @Override
    public Mono<PlayerCharacter> createPlayerCharacter(String playerId, String characterId) {
        log.debug("[Character] Creating player character with existence check: playerId={}, characterId={}",
                playerId, characterId);
        return playerCharacterRepo.findByPlayerIdAndCharacterId(playerId, characterId)
                .flatMap(existing -> {
                    log.error("[Character] PlayerCharacter already exists: id={}", existing.getId());
                    return Mono.<PlayerCharacter>error(new IllegalStateException(
                            "PlayerCharacter already exists for playerId=" + playerId + ", characterId=" + characterId));
                })
                .switchIfEmpty(Mono.defer(() -> doCreatePlayerCharacter(playerId, characterId)));
    }

    private Mono<PlayerCharacter> doCreatePlayerCharacter(String playerId, String characterId) {
        log.info("[Character] Creating new player character: playerId={}, characterId={}", playerId, characterId);
        PlayerCharacter pc = new PlayerCharacter();
        pc.setPlayerId(playerId);
        pc.setCharacterId(characterId);
        pc.setLevel(1);
        pc.setExp(0);
        pc.setEquipment(new GenericCharacterEquipment());   // 初始化空装备
        // talent 暂不设置（保持 null）
        return playerCharacterRepo.save(pc)
                .doOnSuccess(saved -> log.info("[Character] Successfully created player character with id={}", saved.getId()));
    }
}