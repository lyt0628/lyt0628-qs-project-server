package icu.lyt0628.qs.core.client.spawn;

import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.Vector3;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class DefaultSpawnTask implements SpawnTask {
    private final String entityId;
    private final String entityRid;
    private final String prefabPath;
    private final Vector3 position;
    private final Quaternion rotation;
    private final String entityType;
}
