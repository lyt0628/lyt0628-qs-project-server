package top.kzre.negame.game.character.entitybuilder;

import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.Vector3;
import top.kzre.neframework.engine.GameWorld;

public interface EntityContext {
    String getEntityId();

    String getEntityRid();

    String getEntityType();

    top.kzre.neframework.core.Entity getClient();

    GameWorld getWorld();

    String getPrefabPath();

    Vector3 getPosition();

    Quaternion getRotation();

}