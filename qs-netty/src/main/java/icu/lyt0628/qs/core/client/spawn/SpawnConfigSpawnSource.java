package icu.lyt0628.qs.core.client.spawn;

import icu.lyt0628.qs.core.service.entity.EntityService;
import icu.lyt0628.qs.model.entity.SpawnConfig;
import icu.lyt0628.qs.model.entity.SpawnEntry;
import icu.lyt0628.qs.repo.SpawnConfigRepo;
import icu.lyt0628.qs.util.ModelUtils;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 基于 SpawnConfig 文档的生成源。
 * 通过配置ID指定要加载的配置，所有实体生成信息均来自该配置。
 * 可在工厂方法中创建，例如：
 * <pre>
 *   @Bean
 *   public SpawnConfigSpawnSource mySpawnSource(SpawnConfigRepo repo, EntityService entityService) {
 *       return new SpawnConfigSpawnSource("my_config_id", repo, entityService);
 *   }
 * </pre>
 */
@Slf4j
public class SpawnConfigSpawnSource implements SpawnSource {

    private final String configId;                // 绑定的配置文档ID
    private final SpawnConfigRepo configRepo;
    private final EntityService entityService;

    /**
     * @param configId      MongoDB 中 SpawnConfig 的 _id
     * @param configRepo    仓库
     * @param entityService 实体服务，用于根据 entityRid 加载完整实体信息
     */
    public SpawnConfigSpawnSource(String configId,
                                  SpawnConfigRepo configRepo,
                                  EntityService entityService) {
        this.configId = configId;
        this.configRepo = configRepo;
        this.entityService = entityService;
    }

    @Override
    public Mono<SpawnResult> query(SpawnContext context) {
        return configRepo.findById(configId)
                .flatMap(this::buildSpawnResult)
                .switchIfEmpty(Mono.just(new SpawnResult(List.of(), List.of())));
    }

    private Mono<SpawnResult> buildSpawnResult(SpawnConfig config) {
        // 转换 spawnEntries 为 SpawnTask 列表
        Flux<SpawnTask> spawnTasks = Flux.fromIterable(config.getSpawnEntries())
                .flatMap(entry -> entityService.getById(entry.getEntityRid())
                        .map(entity -> new DefaultSpawnTask(
                                entity.getEntityId(),
                                entity.getId(),
                                entity.getPrefab(),
                                ModelUtils.convert(entity.getPosition()),
                                ModelUtils.convert(entity.getRotation()),
                                entity.getType()
                        )));

        // 收集 despawn 实体 rid
        List<String> despawns = config.getDespawnEntries().stream()
                .map(SpawnEntry::getEntityRid)
                .collect(Collectors.toList());

        return spawnTasks.collectList()
                .map(tasks -> (SpawnResult)new SpawnResult(tasks, despawns))
                .switchIfEmpty(Mono.just(new SpawnResult(List.of(), despawns)));
    }

    @Override
    public boolean isDirty(SpawnContext context) {
        // 配置一旦加载通常不变，除非手动触发更新（可扩展缓存失效逻辑）
        return false;
    }
}