package top.kzre.negame.abstraction.entity.event;

import lombok.Value;

public record SpawnEvent(
        String entityId,
        String entityRid,
        String entityType,
        String prefab
) {
}
