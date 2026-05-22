package top.kzre.negame.abstraction.entity.event;

public record SpawnEvent(
        String entityId,
        String entityRid,
        String entityType,
        String prefab
) {
}
