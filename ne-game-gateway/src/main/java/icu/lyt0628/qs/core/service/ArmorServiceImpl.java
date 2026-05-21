package icu.lyt0628.qs.core.service;

import icu.lyt0628.qs.core.model.ArmorInstance;
import icu.lyt0628.qs.model.item.ArmorLevel;
import icu.lyt0628.qs.repo.ArmorModelRepo;
import icu.lyt0628.qs.repo.ArmorRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class ArmorServiceImpl implements ArmorService {

    private final ArmorRepo armorRepo;
    private final ArmorModelRepo armorModelRepo;

    public ArmorServiceImpl(ArmorRepo armorRepo, ArmorModelRepo armorModelRepo) {
        this.armorRepo = armorRepo;
        this.armorModelRepo = armorModelRepo;
        log.info("ArmorServiceImpl initialized");
    }

    @Override
    public Mono<ArmorInstance> getArmorInstance(String armorId) {
        log.debug("Fetching armor instance by id: {}", armorId);
        return armorRepo.findById(armorId)
                .switchIfEmpty(Mono.error(new Exception("Armor not found: " + armorId)))
                .flatMap(armor -> {
                    log.debug("Armor found: id={}, classId={}, level={}", armorId, armor.getClassId(), armor.getLevel());
                    return armorModelRepo.findById(armor.getClassId())
                            .switchIfEmpty(Mono.error(new Exception("ArmorModel not found for classId: " + armor.getClassId())))
                            .map(model -> {
                                // 根据实例等级匹配对应等级的属性配置
                                ArmorLevel matchedLevel = model.getLevels().stream()
                                        .filter(l -> l.getLevel() == armor.getLevel())
                                        .findFirst()
                                        .orElse(null);
                                if (matchedLevel == null) {
                                    log.warn("No ArmorLevel found for level {}, using default level 1", armor.getLevel());
                                    matchedLevel = model.getLevels().stream()
                                            .filter(l -> l.getLevel() == 1)
                                            .findFirst()
                                            .orElseThrow(() -> new RuntimeException("No level data at all for armor model: " + model.getClassId()));
                                }

                                // 组装 ArmorInstance，注意 armorType 和 slot 需要从 ArmorModel 获取
                                // 如果 ArmorModel 中暂无这些字段，请补充或暂时使用默认值
                                return new ArmorInstance(
                                        armor.getId(),
                                        armor.getClassId(),
                                        model.getArmorType(),    // 假设 ArmorModel 有 armorType 字段，若没有请添加
                                        model.getSlot(),         // 假设 ArmorModel 有 slot 字段
                                        armor.getLevel(),
                                        armor.getExp(),
                                        matchedLevel.getHealthPercent(),
                                        matchedLevel.getDefencePercent(),
                                        matchedLevel.getMagicDefencePercent()
                                );
                            });
                })
                .doOnNext(instance -> log.info("ArmorInstance built successfully: id={}, classId={}, level={}",
                        instance.id(), instance.classId(), instance.level()))
                .doOnError(err -> log.error("Failed to build ArmorInstance for armorId: {}", armorId, err));
    }
}