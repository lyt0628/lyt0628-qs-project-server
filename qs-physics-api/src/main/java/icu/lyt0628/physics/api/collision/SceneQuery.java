package icu.lyt0628.physics.api.collision;


import icu.lyt0628.physics.api.Transform;
import icu.lyt0628.physics.api.collision.shape.BoxModel;
import icu.lyt0628.physics.api.collision.shape.CapsuleModel;
import icu.lyt0628.physics.api.collision.shape.CollisionShapeModel;
import icu.lyt0628.physics.api.collision.shape.SphereModel;
import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.rigid.RigidBody;

// 这个模块不是要做组件，它是要封装 JBullet 引擎，以便后面的可以替换
// 所以不要提超出 物理引擎的能力
// JBullet 好了，我们一对一封装就好
public interface SceneQuery {
    /**
     * 射线投射检测
     */
    RaycastResult rayTest(Vector3 from, Vector3 to);
    RaycastResult[] rayTestAll(Vector3 from, Vector3 to);
    /**
     * 扫掠检测
     */
    RaycastResult sweepTest(CapsuleModel shapeModel, Transform from, Transform to);
    RaycastResult sweepTest(SphereModel shapeModel, Transform from, Transform to);
    RaycastResult sweepTest(BoxModel shapeModel, Transform from, Transform to);
    RaycastResult[] sweepTestAll(CapsuleModel shapeModel, Transform from, Transform to);
    RaycastResult[] sweepTestAll(SphereModel shapeModel, Transform from, Transform to);
    RaycastResult[] sweepTestAll(BoxModel shapeModel, Transform from, Transform to);
    /**
     * 重叠检测
     */
    RigidBody[] overlap(SphereModel shapeModel, Transform transform);
    RigidBody[] overlap(CapsuleModel shapeModel, Transform transform);
}
