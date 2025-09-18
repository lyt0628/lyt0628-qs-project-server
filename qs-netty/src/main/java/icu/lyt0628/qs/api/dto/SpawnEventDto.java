package icu.lyt0628.qs.api.dto;

import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.Vector3;
import lombok.Data;

@Data
public class SpawnEventDto {
    private String entityId;
    private String tag;
    private String prefab;
    private boolean initEnable;
    private Vector3 position;
    private Quaternion rotation;
    private String entityRid;
}
