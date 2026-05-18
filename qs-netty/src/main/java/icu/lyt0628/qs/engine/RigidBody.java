package icu.lyt0628.qs.engine;


import icu.lyt0628.physics.api.PhysicWorld;
import icu.lyt0628.physics.api.TransformImpl;
import icu.lyt0628.physics.api.collision.shape.BoxModelImpl;
import icu.lyt0628.physics.api.collision.shape.CollisionShapeModel;
import icu.lyt0628.physics.api.math.QuaternionImpl;
import icu.lyt0628.physics.api.math.Vector3Impl;
import icu.lyt0628.physics.api.rigid.RigidBodyDescImpl;
import lombok.Getter;
import lombok.Setter;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * RigidBody 组件维护一个鼓励引擎中可用的碰撞器形状
 * Rigid 中维护的Transform 才是唯一的位置来源
 */
@Component
@Scope("prototype")
public class RigidBody extends ObjectBehaviourBase {

    private icu.lyt0628.physics.api.rigid.RigidBody rigidBody;
    @Getter
    @Setter
    private float mass = 1f;

    @Getter
    @Setter
    private boolean applyGravity = true;

    @Getter
    @Setter
    private boolean isKinematic;


    @Override
    public void start() {
        if(rigidBody == null){
            GameWorld world = getGameObject().getWorld();
            initRigidBody(world);
        }
        // 启动时候从Transform同步位置
        Transform transform = getGameObject().getTransform();
        setTransform(new TransformImpl(transform.getPosition(), transform.getRotation(), transform.getScale()));
    }

    private void initRigidBody(GameWorld world) {
        PhysicWorld physicWorld = world.getWorld();

        GameObject go = getGameObject();
        CollisionShapeModel shapeModel;
        if(go.containsComponent(MeshHolder.class)){
            shapeModel = go.requireComponent(MeshHolder.class).getMeshModel();
        }else {
            shapeModel = new BoxModelImpl(new Vector3Impl(1f,0.1f,1f));
//            go.addComponent(context.getBean(MeshHolder.class));
//            shapeModel = go.getComponent(MeshHolder.class).getMesh();
        }

        RigidBodyDescImpl bodyDesc = new RigidBodyDescImpl(shapeModel,
                new TransformImpl(Vector3Impl.zero, QuaternionImpl.identity, Vector3Impl.one),
                1, 0, 0, getGameObject(),
                1, -1);
        // 将 创建 rigidbody 的任务交给 world，让world 可以代理做一些动作.
        // 比如说 合并 碰撞体，比如说设置 userdata.
        rigidBody = physicWorld.createRigidBody(bodyDesc);
    }

    @Override
    public void enable() {
        GameWorld world = getGameObject().getWorld();
        world.getWorld().addRigidBody(rigidBody);
    }

    /**
     * disable 时, 不参与物理世界的计算
     */
    @Override
    public void disable() {
        GameWorld world = getGameObject().getWorld();
        world.getWorld().removeRigidBody(rigidBody);
    }

    @Override
    public void onDestroy() {
        GameWorld world = getGameObject().getWorld();
        PhysicWorld physicWorld = world.getWorld();
        if(physicWorld != null){
            physicWorld.removeRigidBody(rigidBody);
        }
    }

    /// 由物理世界控制的变换位置
    icu.lyt0628.physics.api.Transform getTransform(){
        if(rigidBody == null){
            return new TransformImpl();
        }
        return rigidBody.getTransform();
    }

    void setTransform(icu.lyt0628.physics.api.Transform transform){
        rigidBody.setTransform(transform);
    }

}
