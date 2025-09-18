package icu.lyt0628.physics.jbullet.expriemtal.temp;

import com.bulletphysics.collision.broadphase.BroadphaseInterface;
import com.bulletphysics.collision.broadphase.DbvtBroadphase;
import com.bulletphysics.collision.dispatch.CollisionConfiguration;
import com.bulletphysics.collision.dispatch.CollisionDispatcher;
import com.bulletphysics.collision.dispatch.CollisionWorld;
import com.bulletphysics.collision.dispatch.DefaultCollisionConfiguration;
import com.bulletphysics.collision.shapes.*;
import com.bulletphysics.dynamics.DiscreteDynamicsWorld;
import com.bulletphysics.dynamics.RigidBody;
import com.bulletphysics.dynamics.RigidBodyConstructionInfo;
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
import icu.lyt0628.physics.jbullet.JBulletUtils;

import javax.vecmath.Quat4f;
import javax.vecmath.Vector3f;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;

public class BvhTriangleMeshExample {

    public static void main(String[] args) {
        // 1. 初始化物理环境
        BroadphaseInterface broadphase = new DbvtBroadphase();
        CollisionConfiguration collisionConfig = new DefaultCollisionConfiguration();
        CollisionDispatcher dispatcher = new CollisionDispatcher(collisionConfig);
        DiscreteDynamicsWorld world = new DiscreteDynamicsWorld(dispatcher, broadphase, null, collisionConfig);
        world.setGravity(new Vector3f(0, -10, 0));
        //
        JBulletPhysicWorld jbWorld = new JBulletPhysicWorld();

        // 2. 创建立方体的顶点和索引数据
        ObjectArrayList<Vector3f> vertices = new ObjectArrayList<>();
        ObjectArrayList<Integer> indices = new ObjectArrayList<>();

        // 立方体顶点 (8个顶点)
        vertices.add(new Vector3f(-1, -1, -1));
        vertices.add(new Vector3f(1, -1, -1));
        vertices.add(new Vector3f(1, 1, -1));
        vertices.add(new Vector3f(-1, 1, -1));
        vertices.add(new Vector3f(-1, -1, 1));
        vertices.add(new Vector3f(1, -1, 1));
        vertices.add(new Vector3f(1, 1, 1));
        vertices.add(new Vector3f(-1, 1, 1));

        // 立方体三角形索引 (12个三角形)
        int[] cubeIndices = {
                // 底面
                0, 1, 2,  0, 2, 3,
                // 顶面
                4, 6, 5,  4, 7, 6,
                // 前面
                0, 3, 7,  0, 7, 4,
                // 后面
                1, 5, 6,  1, 6, 2,
                // 左面
                0, 4, 5,  0, 5, 1,
                // 右面
                3, 2, 6,  3, 6, 7
        };

        // 添加索引到列表
        for (int index : cubeIndices) {
            indices.add(index);
        }
        var vs = new ArrayList<Vector3>();
        for (Vector3f vertex : vertices) {
            vs.add(JBulletUtils.convert(vertex));
        }
        MeshModelImpl meshModel = new MeshModelImpl(vs, indices);



        RigidBodyDescImpl bodyDesc = new RigidBodyDescImpl(meshModel,
                new TransformImpl(), 0, 0, 0, null,
                1, -1);
        var jbRigidBody = jbWorld.createRigidBody(bodyDesc, false);
        jbWorld.addRigidBody(jbRigidBody);
        // 6. 添加一个测试动态物体（小球）
        addTestSphere(jbWorld);

        // 7. 模拟物理世界
        simulateWorld(jbWorld);
    }

    private static void addTestSphere(PhysicWorld world) {
        Transform startTransform = new Transform();
        startTransform.setIdentity();
        startTransform.origin.set(0, 10, 0); // 起始位置

        BoxModelImpl boxModel = new BoxModelImpl(new Vector3Impl(0.5f, 0.5f, 0.5f));
        RigidBodyDescImpl bodyDesc = new RigidBodyDescImpl(boxModel,
                new TransformImpl(new Vector3Impl(0, 10, 0)), 1, 0, 0, null,
                1, -1);
        icu.lyt0628.physics.api.rigid.RigidBody rigidBody = world.createRigidBody(bodyDesc, false);
        world.addRigidBody(rigidBody);
    }

    private static void simulateWorld(JBulletPhysicWorld jbworld) {
        // 模拟参数
        float timeStep = 1 / 60f;
        DiscreteDynamicsWorld world = jbworld.getWorld();

        // 模拟100步
        for (int i = 0; i < 100; i++) {
            jbworld.update(timeStep);


            // 获取小球位置
            for (var body : world.getCollisionObjectArray()) {
                if (!body.isStaticObject()) {
                    Transform trans = new Transform();
                    ((RigidBody)body).getMotionState().getWorldTransform(trans);
                    System.out.printf("Step %d: Ball at (%.2f, %.2f, %.2f)%n",
                            i, trans.origin.x, trans.origin.y, trans.origin.z);
                }
            }


            var cb = new CollisionWorld.ClosestRayResultCallback(new Vector3f(0, 10, 0), new Vector3f(0, -10, 0));
            world.rayTest(new Vector3f(0, 0, -100),
                    new Vector3f(0, -0, 10),
                    cb);
            if(cb.hasHit()){
                System.out.printf("hit\n");
            }
        }

        // 复原位置
        for (var body : world.getCollisionObjectArray()) {
            if (!body.isStaticObject()) {
                Transform startTransform = new Transform();
                startTransform.setIdentity();
                startTransform.origin.set(0, 10, 0); // 起始位置


                ((RigidBody) body).proceedToTransform(startTransform);
            }
        }

        System.out.printf("reset------------------------------------");

        // 重新模拟
        for (int i = 0; i < 100; i++) {
            jbworld.update(timeStep);


            // 获取小球位置
            for (var body : world.getCollisionObjectArray()) {
                if (!body.isStaticObject()) {
                    Transform trans = new Transform();
                    ((RigidBody)body).getMotionState().getWorldTransform(trans);
                    System.out.printf("Step %d: Ball at (%.2f, %.2f, %.2f)%n",
                            i, trans.origin.x, trans.origin.y, trans.origin.z);
                }
            }


            var cb = new CollisionWorld.ClosestRayResultCallback(new Vector3f(0, 10, 0), new Vector3f(0, -10, 0));
            world.rayTest(new Vector3f(0, 0, -100),
                    new Vector3f(0, -0, 10),
                    cb);
            if(cb.hasHit()){
                System.out.printf("hit\n");
            }
        }
    }
}