package top.kzre.negame.world.world.aoi;

import top.kzre.neframework.engine.GameObject;
import top.kzre.negame.world.entity.EntityManager;
import top.kzre.negame.world.world.player.PlayerManager;

import java.util.List;


public interface AoiStrategy {
    void broadcast(PlayerManager playerManagerImpl,
                   List<GameObject> allEntities,
                   EntityManager entityManager);
}