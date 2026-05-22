package top.kzre.negame.game.character.entitybuilder;

import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.Vector3;
import lombok.AllArgsConstructor;
import lombok.Getter;
import top.kzre.neframework.engine.GameWorld;


@AllArgsConstructor
@Getter
public class EntityContextImpl implements EntityContext {
    private String entityId;
    private String entityRid;
    private String entityType;
    private top.kzre.neframework.core.Entity client;
    private GameWorld world;
    private String prefabPath;
    private Vector3 position;
    private Quaternion rotation;
}
