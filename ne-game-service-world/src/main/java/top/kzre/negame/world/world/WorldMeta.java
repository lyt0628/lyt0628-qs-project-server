package top.kzre.negame.world.world;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 世界元信息，挂载在 GameWorld.attr 上。
 */
@Getter
@AllArgsConstructor
public class WorldMeta {
    private final String worldId;
    private final String ownerId;
    // 可扩展 mapId, createdAt 等
}