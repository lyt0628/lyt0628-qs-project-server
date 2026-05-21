package icu.lyt0628.qs.core.service.player;

import icu.lyt0628.qs.model.item.ArmorSlot;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;

public interface PlayerCharacterEquipmentService {

    Mono<Void> setArmorSlot(Entity client, ArmorSlot slot, String armorId);

    Mono<Void> setCharacterArmor(Entity client, ArmorSlot slot, String characterId, String armorId);
}
