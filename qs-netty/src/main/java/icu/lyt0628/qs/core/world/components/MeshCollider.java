package icu.lyt0628.qs.core.world.components;

import icu.lyt0628.physics.api.collision.shape.CollisionShapeModel;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * FBX 之类的 可能含有层次结构，我们假设只为单个节点，
 * 我们现在的游戏对象
 */
@Component
@Scope("prototype")
public class MeshCollider extends Collider{
    @Override
    protected CollisionShapeModel getShape() {
        MeshHolder meshHolder = getGameObject().getComponent(MeshHolder.class);
        return meshHolder.getMeshModel();
    }
}