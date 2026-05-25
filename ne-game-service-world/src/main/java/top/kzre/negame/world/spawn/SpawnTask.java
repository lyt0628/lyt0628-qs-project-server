package top.kzre.negame.world.spawn;


import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.Vector3;

public interface SpawnTask {
    String getEntityId();

    String getEntityRid();

    String getEntityType();

    String getPrefabPath();

    Vector3 getPosition();

    Quaternion getRotation();
}