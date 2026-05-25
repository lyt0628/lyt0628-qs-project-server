package top.kzre.neframework.engine;

import icu.lyt0628.physics.api.collision.shape.CollisionShapeModel;


/**
 * FBX 之类的 可能含有层次结构，我们假设只为单个节点，
 * 我们现在的游戏对象
 */

public class MeshCollider extends Collider {
    @Override
    protected CollisionShapeModel getShape() {
        MeshHolder meshHolder = getGameObject().requireComponent(MeshHolder.class);
        return meshHolder.getMeshModel();
    }
}