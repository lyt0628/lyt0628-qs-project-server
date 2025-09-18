package icu.lyt0628.physics.jbullet.expriemtal.temp;

import com.bulletphysics.collision.broadphase.BroadphaseInterface;
import com.bulletphysics.collision.broadphase.CollisionFilterGroups;
import com.bulletphysics.collision.broadphase.DbvtBroadphase;
import com.bulletphysics.collision.dispatch.*;
import com.bulletphysics.collision.shapes.*;
import com.bulletphysics.dynamics.DiscreteDynamicsWorld;
import com.bulletphysics.dynamics.RigidBody;
import com.bulletphysics.dynamics.RigidBodyConstructionInfo;
import com.bulletphysics.dynamics.character.KinematicCharacterController;
import com.bulletphysics.linearmath.DefaultMotionState;
import com.bulletphysics.linearmath.Transform;
import com.bulletphysics.util.ObjectArrayList;
import icu.lyt0628.physics.api.PhysicWorld;
import icu.lyt0628.physics.api.TransformImpl;
import icu.lyt0628.physics.api.collision.shape.BoxModelImpl;
import icu.lyt0628.physics.api.collision.shape.MeshModelImpl;
import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.math.Vector3Impl;
import icu.lyt0628.physics.api.rigid.RigidBodyDescImpl;
import icu.lyt0628.physics.jbullet.JBulletPhysicWorld;

import javax.vecmath.AxisAngle4f;
import javax.vecmath.Quat4f;
import javax.vecmath.Vector3f;
import java.util.ArrayList;

public class KCCTest {

    // 存储角色控制器和其关联的幽灵对象
    static class CharacterWrapper {
        public KinematicCharacterController controller;
        public PairCachingGhostObject ghostObject;

        public CharacterWrapper(KinematicCharacterController controller, PairCachingGhostObject ghostObject) {
            this.controller = controller;
            this.ghostObject = ghostObject;
        }
    }

    public static void main(String[] args) {


        JBulletPhysicWorld jbWorld = new JBulletPhysicWorld();
        DiscreteDynamicsWorld world = jbWorld.getWorld();
        CollisionDispatcher dispatcher = jbWorld.getDispatcher();

        // 2. 创建立方体地面
        createGround(jbWorld);

        // 3. 添加一个测试动态物体（小球）
        addTestSphere(jbWorld);

        // 4. 创建角色控制器
        CharacterWrapper characterWrapper = createCharacterController(dispatcher, world);

        // 5. 模拟物理世界（包含角色控制）
        simulateWorld(jbWorld, characterWrapper);
    }

    private static void createGround(JBulletPhysicWorld jbWorld) {
        // 创建立方体地面（静态物体）
        Transform groundTransform = new Transform();
        groundTransform.setIdentity();
        groundTransform.origin.set(0, -2, 0); // 地面位置

        BoxModelImpl groundBox = new BoxModelImpl(new Vector3Impl(10, 1, 10));
        RigidBodyDescImpl groundDesc = new RigidBodyDescImpl(groundBox,
                new TransformImpl(new Vector3Impl(0, -2, 0)), 0, 0, 0, null,
                1, -1);
        var groundBody = jbWorld.createRigidBody(groundDesc, false);
        jbWorld.addRigidBody(groundBody);
    }

    private static void addTestSphere(JBulletPhysicWorld jbWorld) {
        Transform startTransform = new Transform();
        startTransform.setIdentity();
        startTransform.origin.set(0, 10, 0); // 起始位置

        BoxModelImpl boxModel = new BoxModelImpl(new Vector3Impl(0.5f, 0.5f, 0.5f));
        RigidBodyDescImpl bodyDesc = new RigidBodyDescImpl(boxModel,
                new TransformImpl(new Vector3Impl(0, 10, 0)), 1, 0, 0, null,
                1, -1);
        icu.lyt0628.physics.api.rigid.RigidBody rigidBody = jbWorld.createRigidBody(bodyDesc, false);
        jbWorld.addRigidBody(rigidBody);
    }

    // 创建角色控制器
    private static CharacterWrapper createCharacterController(
            CollisionDispatcher dispatcher, DiscreteDynamicsWorld world) {

        // 1. 创建角色碰撞形状（胶囊体）
        float radius = 0.5f;
        float height = 2.0f;
        ConvexShape capsule = new CapsuleShape(radius, height);

        // 2. 创建Ghost对象用于角色碰撞检测
        PairCachingGhostObject ghostObject = new PairCachingGhostObject();
        ghostObject.setCollisionShape(capsule);
        ghostObject.setCollisionFlags( CollisionFlags.CHARACTER_OBJECT);

        // 3. 设置初始位置
        Transform startTransform = new Transform();
        startTransform.setIdentity();
        startTransform.origin.set(new Vector3f(0, 5, 0)); // 初始位置在地面上方
        ghostObject.setWorldTransform(startTransform);

        // 4. 将Ghost对象添加到世界
        world.addCollisionObject(ghostObject,
                CollisionFilterGroups.CHARACTER_FILTER,
                (short) (CollisionFilterGroups.STATIC_FILTER | CollisionFilterGroups.DEFAULT_FILTER));

        // 5. 创建角色控制器
        float stepHeight = 0.35f;
        KinematicCharacterController characterController = new KinematicCharacterController(
                ghostObject, capsule, stepHeight);

        // 6. 将控制器添加到物理世界
        world.addAction(characterController);

        return new CharacterWrapper(characterController, ghostObject);
    }

    private static void simulateWorld(JBulletPhysicWorld jbWorld,
                                      CharacterWrapper characterWrapper) {

        float timeStep = 1 / 60f;
        DiscreteDynamicsWorld world = jbWorld.getWorld();
        KinematicCharacterController characterController = characterWrapper.controller;
        PairCachingGhostObject ghostObject = characterWrapper.ghostObject;

        // 模拟100步
        for (int i = 0; i < 100; i++) {
            // 角色控制逻辑 ==============================
            if (i < 30) {
                // 第一阶段：向前移动
                characterController.setWalkDirection(new Vector3f(0.1f, 0, 0));
            } else if (i < 60) {
                // 第二阶段：跳跃
                if (i == 30) characterController.jump();
                characterController.setWalkDirection(new Vector3f(0.05f, 0, 0));
            } else {
                // 第三阶段：旋转并移动
                characterController.setWalkDirection(new Vector3f(0, 0, 0.1f));
                Quat4f rot = new Quat4f();
                Transform t = ghostObject.getWorldTransform(new Transform());
                t.getRotation(rot);

                // 创建旋转增量
                Quat4f deltaRot = new Quat4f();
                deltaRot.set(new AxisAngle4f(0, 1, 0, 0.05f)); // Y轴旋转

                // 应用旋转
                rot.mul(deltaRot);
                t.setRotation(rot);
                ghostObject.setWorldTransform(t);
            }

            // 更新物理世界 ==============================
            jbWorld.update(timeStep);

            // 打印角色位置 ===============================
            Vector3f charPos = new Vector3f();
            ghostObject.getWorldTransform(new Transform()).origin.get(charPos);
            System.out.printf("Step %d: Character at (%.2f, %.2f, %.2f)%n",
                    i, charPos.x, charPos.y, charPos.z);

            // 打印小球位置 ===============================
            for (CollisionObject body : world.getCollisionObjectArray()) {
                if (body instanceof RigidBody && !body.isStaticObject()) {
                    Transform trans = new Transform();
                    ((RigidBody) body).getMotionState().getWorldTransform(trans);
                    System.out.printf("Step %d: Ball at (%.2f, %.2f, %.2f)%n",
                            i, trans.origin.x, trans.origin.y, trans.origin.z);
                }
            }
        }
    }
}