//package icu.lyt0628.physics.jbullet;
//
//
//import com.bulletphysics.linearmath.Transform;
//import com.bulletphysics.util.ObjectArrayList;
//import icu.lyt0628.physics.api.PhysicsDomainFactory;
//import icu.lyt0628.physics.api.TransformImpl;
//import icu.lyt0628.physics.api.collision.RaycastResult;
//import icu.lyt0628.physics.api.collision.shape.BoxModelImpl;
//
//import icu.lyt0628.physics.api.collision.shape.MeshModelImpl;
//import icu.lyt0628.physics.api.collision.shape.SphereModelImpl;
//import icu.lyt0628.physics.api.math.QuaternionImpl;
//import icu.lyt0628.physics.api.math.Vector3;
//import icu.lyt0628.physics.api.math.Vector3Impl;
//import icu.lyt0628.physics.api.rigid.RigidBody;
//import icu.lyt0628.physics.api.rigid.RigidBodyDescImpl;
//import org.junit.jupiter.api.Assertions;
//import org.junit.jupiter.api.Test;
//
//import javax.vecmath.Vector3f;
//
//class JBulletPhysicWorldTest {
//
//    @Test
//    void Test(){
//
//    }
//
//    @Test
//    void givenBoxWhenRayTestThenHitTheOne(){
//        JBulletPhysicWorld world = new JBulletPhysicWorld();
//        world.setGravity(new Vector3Impl(0, -10, 0));
//
//        BoxModelImpl boxDesc = new BoxModelImpl(new Vector3Impl(1f, 1f, 1f));
//
//        RigidBodyDescImpl bodyDesc = new RigidBodyDescImpl(
//                boxDesc, new TransformImpl(),
//                0f, 0f, 0f, "tag",
//                1, -1
//        );
//        RigidBody rigidBody = world.createRigidBody(bodyDesc);
//
//        RaycastResult result = world.rayTest(
//                new Vector3Impl(0f, 2f, 0f),
//                new Vector3Impl(0f, -1f, 0f));
//        Assertions.assertTrue(result.isHit());
//        Assertions.assertEquals(result.getRigidBody().getUserData(),
//                                rigidBody.getUserData());
//    }
//
//    @Test
//    void givenMeshWhenRayTestThenHitTheOne(){
//        JBulletPhysicWorld world = new JBulletPhysicWorld();
//        PhysicsDomainFactory physicsDomainFactory = new JBulletDomainFactory();
//        world.setGravity(new Vector3Impl(0, -10, 0));
//
//        final int SIZE = 10;
//        final float CELL_SIZE = 1.0f;
//        // 生成顶点
//        ObjectArrayList<Vector3> vertices = new ObjectArrayList<>();
//        ObjectArrayList<Integer> indices = new ObjectArrayList<>();
//
//        vertices.add(new Vector3Impl(-1, -1, -1));
//        vertices.add(new Vector3Impl(1, -1, -1));
//        vertices.add(new Vector3Impl(1, 1, -1));
//        vertices.add(new Vector3Impl(-1, 1, -1));
//        vertices.add(new Vector3Impl(-1, -1, 1));
//        vertices.add(new Vector3Impl(1, -1, 1));
//        vertices.add(new Vector3Impl(1, 1, 1));
//        vertices.add(new Vector3Impl(-1, 1, 1));
//
//        // 立方体三角形索引 (12个三角形)
//        int[] cubeIndices = {
//                // 底面
//                0, 1, 2,  0, 2, 3,
//                // 顶面
//                4, 6, 5,  4, 7, 6,
//                // 前面
//                0, 3, 7,  0, 7, 4,
//                // 后面
//                1, 5, 6,  1, 6, 2,
//                // 左面
//                0, 4, 5,  0, 5, 1,
//                // 右面
//                3, 2, 6,  3, 6, 7
//        };
//
//        // 添加索引到列表
//        for (int index : cubeIndices) {
//            indices.add(index);
//        }
//        MeshModelImpl meshDesc = new MeshModelImpl(vertices, indices);
//        RigidBodyDescImpl bodyDesc = new RigidBodyDescImpl(
//                meshDesc, new TransformImpl(),
//                1f, 0f, 0f, "tag",
//                1, -1
//        );
//        RigidBody rigidBody = world.createRigidBody(bodyDesc);
//
//        RaycastResult result = world.rayTest(
//                new Vector3Impl(  0f, 10f, -0f),
//                new Vector3Impl(0f, 0f, -0f));
//        Assertions.assertTrue(result.isHit());
//        Assertions.assertEquals(result.getRigidBody().getUserData(),
//                rigidBody.getUserData());
//    }
//
//    @Test
//    void testOverlap() {
//        JBulletPhysicWorld world = new JBulletPhysicWorld();
//        PhysicsDomainFactory physicsDomainFactory = new JBulletDomainFactory();
//        // 创建一个球体刚体，放在原点
//        SphereModelImpl sphereModel = new SphereModelImpl(1.0f);
//        RigidBodyDescImpl sphereBodyDesc = new RigidBodyDescImpl(
//                sphereModel,
//                new TransformImpl(),
//                1f, 0f, 0f, "sphere",
//                1, -1
//        );
//        RigidBody sphereBody = world.createRigidBody(sphereBodyDesc);
//
//        // 创建一个远离的球体刚体
//        icu.lyt0628.physics.api.Transform transform = new TransformImpl(
//                new Vector3Impl(10, 0, 0),
//                QuaternionImpl.identity);
//
//
//        RigidBodyDescImpl farSphereBodyDesc = new RigidBodyDescImpl(
//                sphereModel,
//                transform,
//                1f, 0f, 0f, "farSphere",
//                1, -1
//        );
//        RigidBody farSphereBody = world.createRigidBody(farSphereBodyDesc);
//
//        // 创建一个重叠测试球体，包围原点
//        SphereModelImpl overlapTestModel = new SphereModelImpl(2.0f);
//        icu.lyt0628.physics.api.Transform overlapTransform = new TransformImpl();
//        // 执行overlap
//        RigidBody[] overlapped = world.overlap(overlapTestModel, overlapTransform);
//
//        // 应该能检测到sphereBody，但不能检测到farSphereBody
//        boolean foundSphere = false;
//        boolean foundFarSphere = false;
//        for (RigidBody rb : overlapped) {
//            if (rb.getUserData().equals("sphere")) foundSphere = true;
//            if (rb.getUserData().equals("farSphere")) foundFarSphere = true;
//        }
//        Assertions.assertTrue(foundSphere, "Should overlap with sphere at origin");
//        Assertions.assertFalse(foundFarSphere, "Should not overlap with far sphere");
//    }
//
//    @Test
//    void testRayTestAll() {
//        JBulletPhysicWorld world = new JBulletPhysicWorld();
//        PhysicsDomainFactory physicsDomainFactory = new JBulletDomainFactory();
//
//        // 创建两个立方体刚体，分别放在(0,0,0)和(0,5,0)
//        BoxModelImpl boxModel = new BoxModelImpl(new Vector3Impl(1f, 1f, 1f));
//
//        // box1在(0,0,0)
//        RigidBodyDescImpl box1Desc = new RigidBodyDescImpl(
//                boxModel,
//                new TransformImpl(),
//                0f, 0f, 0f, "box1", 1, -1
//        );
//        RigidBody box1 = world.createRigidBody(box1Desc);
//
//        // box2在(0,5,0)
//        RigidBodyDescImpl box2Desc = new RigidBodyDescImpl(
//                boxModel,
//                new TransformImpl(new Vector3Impl(0f, 5f, 0f)),
//                0f, 0f, 0f, "box2", 1, -1
//        );
//        RigidBody box2 = world.createRigidBody(box2Desc);
//
//        // 射线从(0,10,0)射向(0,-10,0)，应穿过两个盒子
//        RaycastResult[] results = world.rayTestAll(
//                new Vector3Impl(0f, 10f, 0f),
//                new Vector3Impl(0f, -10f, 0f));
//
//        boolean hitBox1 = false;
//        boolean hitBox2 = false;
//        for (RaycastResult result : results) {
//            if (result.isHit() && result.getRigidBody() != null) {
//                Object tag = result.getRigidBody().getUserData();
//                if ("box1".equals(tag)) hitBox1 = true;
//                if ("box2".equals(tag)) hitBox2 = true;
//            }
//        }
//        Assertions.assertTrue(hitBox1, "Should hit box1");
//        Assertions.assertTrue(hitBox2, "Should hit box2");
//    }
//
//    @Test
//    void testComputePenetration() {
//        JBulletPhysicWorld world = new JBulletPhysicWorld();
//        PhysicsDomainFactory physicsDomainFactory = new JBulletDomainFactory();
//
//        // 创建两个重叠的球体
//        float radius = 1.0f;
//        SphereModelImpl sphereModel = new SphereModelImpl(radius);
//
//        // 球体A在原点
//        RigidBodyDescImpl bodyDescA = new RigidBodyDescImpl(
//                sphereModel,
//                new TransformImpl(),
//                1f, 0f, 0f, "A",
//                1, -1
//        );
//        RigidBody bodyA = world.createRigidBody(bodyDescA);
//
//        // 球体B沿X轴偏移1.5个单位（重叠0.5）
//        icu.lyt0628.physics.api.Transform transformB = new TransformImpl(new Vector3Impl(1.5f, 0f, 0f));
//        RigidBodyDescImpl bodyDescB = new RigidBodyDescImpl(
//                sphereModel,
//                transformB,
//                1f, 0f, 0f, "B",
//                1, -1
//        );
//        RigidBody bodyB = world.createRigidBody(bodyDescB);
//
//        // 确保执行过了碰撞检测
//        world.getWorld().performDiscreteCollisionDetection();
//
//        // 计算穿透
//        var result = world.computePenetration(bodyA, bodyB);
//
//        Assertions.assertTrue(result.isPenetration(), "应该检测到穿透");
//        // 两球体中心距离为1.5，半径和为2，穿透深度应为0.5
//        Assertions.assertEquals(0.5f, result.getDistance(), 0.01f, "穿透深度应为0.5");
//        // 穿透方向应为X轴正方向
//        Assertions.assertEquals(-1.0f, result.getDirection().getX(), 0.01f, "穿透方向应为X轴正方向");
//        Assertions.assertEquals(0.0f, result.getDirection().getY(), 0.01f);
//        Assertions.assertEquals(0.0f, result.getDirection().getZ(), 0.01f);
//    }
//
//    @Test
//    void testCapsuleSweepTestAll() {
//        JBulletPhysicWorld world = new JBulletPhysicWorld();
//
//        // 创建一个胶囊体模型
//        float capsuleRadius = 0.5f;
//        float capsuleHeight = 2.0f;
//        icu.lyt0628.physics.api.collision.shape.CapsuleModelImpl capsuleModel =
//                new icu.lyt0628.physics.api.collision.shape.CapsuleModelImpl(capsuleRadius, capsuleHeight);
//
//        // 在场景中放置两个盒子，分别在胶囊体扫掠路径的起点和终点附近
//        BoxModelImpl box1 = new BoxModelImpl(new Vector3Impl(1f, 1f, 1f));
//        BoxModelImpl box2 = new BoxModelImpl(new Vector3Impl(1f, 1f, 1f));
//
//        // box1在(0,0,0)
//        RigidBodyDescImpl box1Desc = new RigidBodyDescImpl(
//                box1, new TransformImpl(), 0f, 0f, 0f, "box1", 1, -1
//        );
//        RigidBody rb1 = world.createRigidBody(box1Desc);
//
//        // box2在(5,0,0)
//        RigidBodyDescImpl box2Desc = new RigidBodyDescImpl(
//                box2, new TransformImpl(new Vector3Impl(5f, 0f, 0f)), 0f, 0f, 0f, "box2", 1, -1
//        );
//        RigidBody rb2 = world.createRigidBody(box2Desc);
//
//        // 胶囊体从(-2,0,0)扫掠到(7,0,0)
//
//        world.getWorld().performDiscreteCollisionDetection();
//
//        // 执行sweepTestAll
//        var results = world.sweepTestAll(capsuleModel,
//                new TransformImpl(new Vector3Impl(-2f, 0f, 0f)),
//                new TransformImpl(new Vector3Impl(7f, 0f, 0f)));
//
//        // 应该能检测到两个盒子的碰撞
//        boolean hitBox1 = false;
//        boolean hitBox2 = false;
//        for (RaycastResult result : results) {
//            if (result.isHit() && result.getRigidBody() != null) {
//                Object tag = result.getRigidBody().getUserData();
//                if ("box1".equals(tag)) hitBox1 = true;
//                if ("box2".equals(tag)) hitBox2 = true;
//            }
//        }
//        Assertions.assertTrue(hitBox1, "Should hit box1 during sweep");
//        Assertions.assertTrue(hitBox2, "Should hit box2 during sweep");
//    }
//
//    @Test
//    void testCapsuleSweepTestAllWithSphere() {
//        JBulletPhysicWorld world = new JBulletPhysicWorld();
//
//        // 创建一个胶囊体模型
//        float capsuleRadius = 0.5f;
//        float capsuleHeight = 2.0f;
//        icu.lyt0628.physics.api.collision.shape.CapsuleModelImpl capsuleModel =
//                new icu.lyt0628.physics.api.collision.shape.CapsuleModelImpl(capsuleRadius, capsuleHeight);
//
//        // 创建一个球体
//        SphereModelImpl sphereModel = new SphereModelImpl(1.0f);
//        RigidBodyDescImpl sphereDesc = new RigidBodyDescImpl(
//                sphereModel, new TransformImpl(new Vector3Impl(2f, 0f, 0f)), 0f, 0f, 0f, "sphere", 1, -1
//        );
//        RigidBody sphere = world.createRigidBody(sphereDesc);
//
//        world.getWorld().performDiscreteCollisionDetection();
//
//        // 胶囊体从(0,0,0)扫掠到(4,0,0)，应该与球体碰撞
//        var results = world.sweepTestAll(capsuleModel,
//                new TransformImpl(new Vector3Impl(0f, 0f, 0f)),
//                new TransformImpl(new Vector3Impl(4f, 0f, 0f)));
//
//        boolean hitSphere = false;
//        for (RaycastResult result : results) {
//            if (result.isHit() && result.getRigidBody() != null) {
//                Object tag = result.getRigidBody().getUserData();
//                if ("sphere".equals(tag)) hitSphere = true;
//            }
//        }
//        Assertions.assertTrue(hitSphere, "Should hit sphere during sweep");
//    }
//
//    @Test
//    void testCapsuleSweepTestAllWithMesh() {
//        JBulletPhysicWorld world = new JBulletPhysicWorld();
//
//        // 创建一个胶囊体模型
//        float capsuleRadius = 0.5f;
//        float capsuleHeight = 2.0f;
//        icu.lyt0628.physics.api.collision.shape.CapsuleModelImpl capsuleModel =
//                new icu.lyt0628.physics.api.collision.shape.CapsuleModelImpl(capsuleRadius, capsuleHeight);
//
//        // 创建一个网格（立方体）
//        ObjectArrayList<Vector3> vertices = new ObjectArrayList<>();
//        ObjectArrayList<Integer> indices = new ObjectArrayList<>();
//
//        vertices.add(new Vector3Impl(-1, -1, -1));
//        vertices.add(new Vector3Impl(1, -1, -1));
//        vertices.add(new Vector3Impl(1, 1, -1));
//        vertices.add(new Vector3Impl(-1, 1, -1));
//        vertices.add(new Vector3Impl(-1, -1, 1));
//        vertices.add(new Vector3Impl(1, -1, 1));
//        vertices.add(new Vector3Impl(1, 1, 1));
//        vertices.add(new Vector3Impl(-1, 1, 1));
//
//        int[] cubeIndices = {
//                0, 1, 2,  0, 2, 3,
//                4, 6, 5,  4, 7, 6,
//                0, 3, 7,  0, 7, 4,
//                1, 5, 6,  1, 6, 2,
//                0, 4, 5,  0, 5, 1,
//                3, 2, 6,  3, 6, 7
//        };
//
//        for (int index : cubeIndices) {
//            indices.add(index);
//        }
//
//        MeshModelImpl meshModel = new MeshModelImpl(vertices, indices);
//        RigidBodyDescImpl meshDesc = new RigidBodyDescImpl(
//                meshModel, new TransformImpl(new Vector3Impl(3f, 0f, 0f)), 0f, 0f, 0f, "mesh", 1, -1
//        );
//        RigidBody mesh = world.createRigidBody(meshDesc);
//
//        world.getWorld().performDiscreteCollisionDetection();
//
//        // 胶囊体从(0,0,0)扫掠到(5,0,0)，应该与网格碰撞
//        var results = world.sweepTestAll(capsuleModel,
//                new TransformImpl(new Vector3Impl(0f, 0f, 0f)),
//                new TransformImpl(new Vector3Impl(5f, 0f, 0f)));
//
//        boolean hitMesh = false;
//        for (RaycastResult result : results) {
//            if (result.isHit() && result.getRigidBody() != null) {
//                Object tag = result.getRigidBody().getUserData();
//                if ("mesh".equals(tag)) hitMesh = true;
//            }
//        }
//        Assertions.assertTrue(hitMesh, "Should hit mesh during sweep");
//    }
//
//    @Test
//    void testCapsuleSweepTestAllNoCollision() {
//        JBulletPhysicWorld world = new JBulletPhysicWorld();
//
//        // 创建一个胶囊体模型
//        float capsuleRadius = 0.5f;
//        float capsuleHeight = 2.0f;
//        icu.lyt0628.physics.api.collision.shape.CapsuleModelImpl capsuleModel =
//                new icu.lyt0628.physics.api.collision.shape.CapsuleModelImpl(capsuleRadius, capsuleHeight);
//
//        // 创建一个远离的盒子
//        BoxModelImpl box = new BoxModelImpl(new Vector3Impl(1f, 1f, 1f));
//        RigidBodyDescImpl boxDesc = new RigidBodyDescImpl(
//                box, new TransformImpl(new Vector3Impl(10f, 0f, 0f)), 0f, 0f, 0f, "farBox", 1, -1
//        );
//        RigidBody farBox = world.createRigidBody(boxDesc);
//
//        world.getWorld().performDiscreteCollisionDetection();
//
//        // 胶囊体从(0,0,0)扫掠到(2,0,0)，不应该与远处的盒子碰撞
//        var results = world.sweepTestAll(capsuleModel,
//                new TransformImpl(new Vector3Impl(0f, 0f, 0f)),
//                new TransformImpl(new Vector3Impl(2f, 0f, 0f)));
//
//        boolean hitFarBox = false;
//        for (RaycastResult result : results) {
//            if (result.isHit() && result.getRigidBody() != null) {
//                Object tag = result.getRigidBody().getUserData();
//                if ("farBox".equals(tag)) hitFarBox = true;
//            }
//        }
//        Assertions.assertFalse(hitFarBox, "Should not hit far box during sweep");
//    }
//
//
//
//    @Test
//    void testCapsuleSweepTestAllEdgeCase() {
//        JBulletPhysicWorld world = new JBulletPhysicWorld();
//
//        // 创建一个胶囊体模型
//        float capsuleRadius = 0.5f;
//        float capsuleHeight = 2.0f;
//        icu.lyt0628.physics.api.collision.shape.CapsuleModelImpl capsuleModel =
//                new icu.lyt0628.physics.api.collision.shape.CapsuleModelImpl(capsuleRadius, capsuleHeight);
//
//        // 创建一个刚好在路径边缘的盒子
//        BoxModelImpl box = new BoxModelImpl(new Vector3Impl(0.1f, 0.1f, 0.1f));
//        RigidBodyDescImpl boxDesc = new RigidBodyDescImpl(
//                box, new TransformImpl(new Vector3Impl(1.5f, 0.6f, 0f)), 0f, 0f, 0f, "edgeBox", 1, -1
//        );
//        RigidBody edgeBox = world.createRigidBody(boxDesc);
//
//        world.getWorld().performDiscreteCollisionDetection();
//
//        // 胶囊体从(0,0,0)扫掠到(3,0,0)，应该刚好碰到边缘的盒子
//        var results = world.sweepTestAll(capsuleModel,
//                new TransformImpl(new Vector3Impl(0f, 0f, 0f)),
//                new TransformImpl(new Vector3Impl(3f, 0f, 0f)));
//
//        boolean hitEdgeBox = false;
//        for (RaycastResult result : results) {
//            if (result.isHit() && result.getRigidBody() != null) {
//                Object tag = result.getRigidBody().getUserData();
//                if ("edgeBox".equals(tag)) hitEdgeBox = true;
//            }
//        }
//        Assertions.assertTrue(hitEdgeBox, "Should hit edge box during sweep");
//    }
//
//    @Test
//    void testCapsuleSweepTestAllMultipleObjects() {
//        JBulletPhysicWorld world = new JBulletPhysicWorld();
//
//        // 创建一个胶囊体模型
//        float capsuleRadius = 0.5f;
//        float capsuleHeight = 2.0f;
//        icu.lyt0628.physics.api.collision.shape.CapsuleModelImpl capsuleModel =
//                new icu.lyt0628.physics.api.collision.shape.CapsuleModelImpl(capsuleRadius, capsuleHeight);
//
//        // 创建多个不同形状的物体
//        BoxModelImpl box1 = new BoxModelImpl(new Vector3Impl(1f, 1f, 1f));
//        BoxModelImpl box2 = new BoxModelImpl(new Vector3Impl(0.5f, 0.5f, 0.5f));
//        SphereModelImpl sphere = new SphereModelImpl(0.8f);
//
//        RigidBodyDescImpl box1Desc = new RigidBodyDescImpl(
//                box1, new TransformImpl(new Vector3Impl(2f, 0f, 0f)), 0f, 0f, 0f, "box1", 1, -1
//        );
//        RigidBodyDescImpl box2Desc = new RigidBodyDescImpl(
//                box2, new TransformImpl(new Vector3Impl(4f, 0f, 0f)), 0f, 0f, 0f, "box2", 1, -1
//        );
//        RigidBodyDescImpl sphereDesc = new RigidBodyDescImpl(
//                sphere, new TransformImpl(new Vector3Impl(6f, 0f, 0f)), 0f, 0f, 0f, "sphere", 1, -1
//        );
//
//        RigidBody rb1 = world.createRigidBody(box1Desc);
//        RigidBody rb2 = world.createRigidBody(box2Desc);
//        RigidBody rb3 = world.createRigidBody(sphereDesc);
//
//        world.getWorld().performDiscreteCollisionDetection();
//
//        // 胶囊体从(0,0,0)扫掠到(8,0,0)，应该与所有三个物体碰撞
//        var results = world.sweepTestAll(capsuleModel,
//                new TransformImpl(new Vector3Impl(0f, 0f, 0f)),
//                new TransformImpl(new Vector3Impl(8f, 0f, 0f)));
//
//        boolean hitBox1 = false;
//        boolean hitBox2 = false;
//        boolean hitSphere = false;
//
//        for (RaycastResult result : results) {
//            if (result.isHit() && result.getRigidBody() != null) {
//                Object tag = result.getRigidBody().getUserData();
//                if ("box1".equals(tag)) hitBox1 = true;
//                if ("box2".equals(tag)) hitBox2 = true;
//                if ("sphere".equals(tag)) hitSphere = true;
//            }
//        }
//
//        Assertions.assertTrue(hitBox1, "Should hit box1 during sweep");
//        Assertions.assertTrue(hitBox2, "Should hit box2 during sweep");
//        Assertions.assertTrue(hitSphere, "Should hit sphere during sweep");
//    }
//
//    @Test
//    void testCapsuleSweepTestAllVerticalMovement() {
//        JBulletPhysicWorld world = new JBulletPhysicWorld();
//
//        // 创建一个胶囊体模型
//        float capsuleRadius = 0.5f;
//        float capsuleHeight = 2.0f;
//        icu.lyt0628.physics.api.collision.shape.CapsuleModelImpl capsuleModel =
//                new icu.lyt0628.physics.api.collision.shape.CapsuleModelImpl(capsuleRadius, capsuleHeight);
//
//        // 创建一个水平放置的盒子
//        BoxModelImpl box = new BoxModelImpl(new Vector3Impl(1f, 1f, 1f));
//        RigidBodyDescImpl boxDesc = new RigidBodyDescImpl(
//                box, new TransformImpl(new Vector3Impl(0f, 3f, 0f)), 0f, 0f, 0f, "verticalBox", 1, -1
//        );
//        RigidBody verticalBox = world.createRigidBody(boxDesc);
//
//        world.getWorld().performDiscreteCollisionDetection();
//
//        // 胶囊体从(0,0,0)垂直向上扫掠到(0,5,0)
//        var results = world.sweepTestAll(capsuleModel,
//                new TransformImpl(new Vector3Impl(0f, 0f, 0f)),
//                new TransformImpl(new Vector3Impl(0f, 5f, 0f)));
//
//        boolean hitVerticalBox = false;
//        for (RaycastResult result : results) {
//            if (result.isHit() && result.getRigidBody() != null) {
//                Object tag = result.getRigidBody().getUserData();
//                if ("verticalBox".equals(tag)) hitVerticalBox = true;
//            }
//        }
//        Assertions.assertTrue(hitVerticalBox, "Should hit vertical box during vertical sweep");
//    }
//
//    @Test
//    void testCapsuleSweepTestAllDiagonalMovement() {
//        JBulletPhysicWorld world = new JBulletPhysicWorld();
//
//        // 创建一个胶囊体模型
//        float capsuleRadius = 0.5f;
//        float capsuleHeight = 2.0f;
//        icu.lyt0628.physics.api.collision.shape.CapsuleModelImpl capsuleModel =
//                new icu.lyt0628.physics.api.collision.shape.CapsuleModelImpl(capsuleRadius, capsuleHeight);
//
//        // 创建一个盒子
//        BoxModelImpl box = new BoxModelImpl(new Vector3Impl(1f, 1f, 1f));
//        RigidBodyDescImpl boxDesc = new RigidBodyDescImpl(
//                box, new TransformImpl(new Vector3Impl(2f, 2f, 0f)), 0f, 0f, 0f, "diagonalBox", 1, -1
//        );
//        RigidBody diagonalBox = world.createRigidBody(boxDesc);
//
//        world.getWorld().performDiscreteCollisionDetection();
//
//        // 胶囊体从(0,0,0)对角线扫掠到(4,4,0)
//        var results = world.sweepTestAll(capsuleModel,
//                new TransformImpl(new Vector3Impl(0f, 0f, 0f)),
//                new TransformImpl(new Vector3Impl(4f, 4f, 0f)));
//
//        boolean hitDiagonalBox = false;
//        for (RaycastResult result : results) {
//            if (result.isHit() && result.getRigidBody() != null) {
//                Object tag = result.getRigidBody().getUserData();
//                if ("diagonalBox".equals(tag)) hitDiagonalBox = true;
//            }
//        }
//        Assertions.assertTrue(hitDiagonalBox, "Should hit diagonal box during diagonal sweep");
//    }
//    @Test
//    void testCapsuleSweepTestAllResultValues() {
//        JBulletPhysicWorld world = new JBulletPhysicWorld();
//
//        // 创建一个胶囊体模型
//        float capsuleRadius = 0.5f;
//        float capsuleHeight = 2.0f;
//        icu.lyt0628.physics.api.collision.shape.CapsuleModelImpl capsuleModel =
//                new icu.lyt0628.physics.api.collision.shape.CapsuleModelImpl(capsuleRadius, capsuleHeight);
//
//        // 创建一个盒子，放在(2,0,0)
//        BoxModelImpl box = new BoxModelImpl(new Vector3Impl(1.0f, 1.0f, 1.0f));
//        RigidBodyDescImpl boxDesc = new RigidBodyDescImpl(
//                box, new TransformImpl(new Vector3Impl(2.0f, 0.0f, 0.0f)), 0.0f, 0.0f, 0.0f, "testBox", 1, -1
//        );
//        RigidBody testBox = world.createRigidBody(boxDesc);
//
//        world.getWorld().performDiscreteCollisionDetection();
//
//        // 胶囊体从(0,0,0)扫掠到(4,0,0)
//        var results = world.sweepTestAll(
//                capsuleModel,
//                new TransformImpl(new Vector3Impl(0.0f, 0.0f, 0.0f)),
//                new TransformImpl(new Vector3Impl(4.0f, 0.0f, 0.0f))
//        );
//
//        boolean found = false;
//        for (RaycastResult result : results) {
//            if (result.isHit() && result.getRigidBody() != null) {
//                Object tag = result.getRigidBody().getUserData();
//                if ("testBox".equals(tag)) {
//                    found = true;
//                    // 检查point、normal、fraction等
//                    Vector3 point = result.getPoint();
//                    Vector3 normal = result.getNormal();
//                    float fraction = point.distance(new Vector3Impl(0.0f, 0.0f, 0.0f)) / 4.0f;
//
//                    // point 应该在盒子表面附近，x约为1-(胶囊半径+盒子半长)=0.5
//                    // 胶囊体从(0,0,0)到(4,0,0)，盒子中心在(2,0,0)，半长1，最近表面x=1
//                    // 胶囊体半径0.5，碰撞点应在x=1-0.5=0.5的地方（但SweepTest通常返回碰撞时胶囊体中心的位置）
//                    // fraction 应该约为 (1.0f-0.5f)/4.0f = 0.125
//                    // 但实际实现可能略有不同，允许一定误差
//
//                    Assertions.assertNotNull(point, "Point should not be null");
//                    Assertions.assertEquals(1.0f, point.getX(), 0.01f, "Point X should be near box surface");
//                    Assertions.assertEquals(0.0f, point.getY(), 0.01f, "Point Y should be near 0");
//                    Assertions.assertEquals(0.0f, point.getZ(), 0.01f, "Point Z should be near 0");
//
//                    Assertions.assertNotNull(normal, "Normal should not be null");
//                    // 法线应大致指向-x方向
//                    Assertions.assertEquals(-1.0f, normal.getX(), 0.01f, "Normal X should be -1");
//                    Assertions.assertEquals(0.0f, normal.getY(), 0.01f, "Normal Y should be 0");
//                    Assertions.assertEquals(0.0f, normal.getZ(), 0.01f, "Normal Z should be 0");
//
//                    // fraction 应该小于1且大于0
//                    Assertions.assertTrue(fraction > 0.0f && fraction < 1.0f, "Fraction should be between 0 and 1");
//
//                    // rigidBody 应该是testBox
//                    Assertions.assertEquals(testBox, result.getRigidBody(), "RigidBody should be testBox");
//                }
//            }
//        }
//        Assertions.assertTrue(found, "Should hit testBox and check result values");
//    }
//}
