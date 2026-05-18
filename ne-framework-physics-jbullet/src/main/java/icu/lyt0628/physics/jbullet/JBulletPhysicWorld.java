package icu.lyt0628.physics.jbullet;

import com.bulletphysics.collision.broadphase.BroadphaseInterface;
import com.bulletphysics.collision.broadphase.CollisionAlgorithm;
import com.bulletphysics.collision.broadphase.DbvtBroadphase;
import com.bulletphysics.collision.dispatch.*;
import com.bulletphysics.collision.narrowphase.ManifoldPoint;
import com.bulletphysics.collision.narrowphase.PersistentManifold;
import com.bulletphysics.collision.shapes.*;
import com.bulletphysics.collision.shapes.CollisionShape;
import com.bulletphysics.dynamics.DiscreteDynamicsWorld;
import com.bulletphysics.dynamics.DynamicsWorld;
import com.bulletphysics.dynamics.InternalTickCallback;
import com.bulletphysics.dynamics.RigidBodyConstructionInfo;
import com.bulletphysics.linearmath.DefaultMotionState;
import com.bulletphysics.linearmath.VectorUtil;
import icu.lyt0628.physics.api.ComputePenetrationResult;
import icu.lyt0628.physics.api.ComputePenetrationResultImpl;
import icu.lyt0628.physics.api.PhysicWorld;
import icu.lyt0628.physics.api.Transform;
import icu.lyt0628.physics.api.collision.*;
import icu.lyt0628.physics.api.collision.shape.*;
import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.math.Vector3Impl;
import icu.lyt0628.physics.api.rigid.RigidBody;
import icu.lyt0628.physics.api.rigid.RigidBodyDesc;
import lombok.Getter;

import javax.vecmath.Vector3f;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;



public class JBulletPhysicWorld implements PhysicWorld, SceneQuery {

    @Getter
    private final DiscreteDynamicsWorld world;
    @Getter
    CollisionDispatcher dispatcher;

    private final CompositeCollisionListener listener = new CompositeCollisionListener();
    private final Map<com.bulletphysics.dynamics.RigidBody, RigidBody> bodyWrapperCache = new HashMap<>();

    public JBulletPhysicWorld() {
        BroadphaseInterface broadphase = new DbvtBroadphase();
        CollisionConfiguration collisionConfig = new DefaultCollisionConfiguration();
        dispatcher = new CollisionDispatcher(collisionConfig);
        world = new DiscreteDynamicsWorld(dispatcher, broadphase, null, collisionConfig);
        world.setGravity(new Vector3f(0, -10, 0));

        InternalCollisionCallback collisionCallback = new InternalCollisionCallback();
        world.setInternalTickCallback(collisionCallback, null);
    }


    @Override
    public SceneQuery getScene() {
        return this;
    }

    @Override
    public void update(float deltaTime) {
        if(world != null){
            world.stepSimulation(deltaTime, 5);
        }
    }

    @Override
    public RigidBody createRigidBody(RigidBodyDesc desc) {
        return createRigidBody( desc, true) ;
    }

    @Override
    public RigidBody createRigidBody(RigidBodyDesc desc, boolean autoAdd) {

        CollisionShape shape = convertShape(desc.getShapeDesc());

        DefaultMotionState motionState = new DefaultMotionState(JBulletUtils.convert(desc.getTransform()));

        Vector3f localInertia = new Vector3f(0, 0, 0);
        if (desc.getShapeDesc().getType() != ShapeType.MESH) {
            shape.calculateLocalInertia(desc.getMass(), localInertia);
        }


        RigidBodyConstructionInfo rbInfo = new RigidBodyConstructionInfo(
                desc.getMass(), motionState, shape, localInertia
        );
        com.bulletphysics.dynamics.RigidBody rigidBody = new com.bulletphysics.dynamics.RigidBody(rbInfo);
        rigidBody.setUserPointer(desc.getUserData());

        var wrapper = new JBulletRigidBody(rigidBody);
        if(autoAdd){
            addRigidBody(wrapper);
        }

        return wrapper;
    }

    private CollisionShape convertShape(CollisionShapeModel desc){
        if(desc == null){
            throw new IllegalArgumentException("Collision shape description cannot be null");
        }
        switch (desc.getType()){
            case BOX -> {
                BoxModel boxDesc = (BoxModel) desc;
                return convertBox(boxDesc);
            }
            case SPHERE -> {
                SphereModel sphereDesc = (SphereModel) desc;
                return convertSphere(sphereDesc);
            }
            case CAPSULE -> {
                CapsuleModel capsuleDesc = (CapsuleModel) desc;
                return convertCapsule(capsuleDesc);
            }
            case MESH -> {
                MeshModel meshDesc = (MeshModel) desc;
                Vector3[] vertices = meshDesc.getVertices();
                int[] indices = meshDesc.getIndices();
                return createMesh(vertices,indices);
            }
            default -> throw new IllegalArgumentException("Unsupported collision shape type: " + desc.getType());
        }
    }

    private static CapsuleShape convertCapsule(CapsuleModel capsuleDesc) {
        var radius = capsuleDesc.getRadius();
        var height = capsuleDesc.getHeight();
        return new CapsuleShape(radius, height);
    }

    private static SphereShape convertSphere(SphereModel sphereDesc) {
        var radius = sphereDesc.getRadius();
        return new SphereShape(radius);
    }

    private static BoxShape convertBox(BoxModel boxDesc) {
        var halfExtents = boxDesc.getHalfExtents();
        return new BoxShape(new Vector3f(halfExtents.getX(), halfExtents.getY(), halfExtents.getZ()));
    }

    public static BvhTriangleMeshShape createMesh(Vector3[] vertices, int[] indices) {

        // 创建顶点缓冲区
        ByteBuffer vertexBuffer = ByteBuffer.allocate(vertices.length * 3 *  Float.BYTES)
                .order(ByteOrder.nativeOrder());
        for (var v : vertices) {
            vertexBuffer.putFloat(v.getX()).putFloat(v.getY()).putFloat(v.getZ());
        }
        vertexBuffer.flip();

        // 创建索引缓冲区
        ByteBuffer indexBuffer = ByteBuffer.allocate(indices.length * Integer.BYTES)
                .order(ByteOrder.nativeOrder());

        for (int index : indices) {
            indexBuffer.putInt(index);
        }
        indexBuffer.flip();

        // 构建三角形网格
        TriangleIndexVertexArray tiva = new TriangleIndexVertexArray(
                indices.length / 3,
                indexBuffer,
                3 * Integer.BYTES,
                vertices.length,
                vertexBuffer,
                3 * Float.BYTES
        );

        return new BvhTriangleMeshShape(tiva, true);
    }

    @Override
    public void  addRigidBody(RigidBody body){
        if(body == null){
            return;
        }
        if(bodyWrapperCache.containsValue(body)){
            return;
        }
        if (body instanceof JBulletRigidBody) {
            com.bulletphysics.dynamics.RigidBody bulletBody = ((JBulletRigidBody) body).getInternal();
            world.addRigidBody(bulletBody);
            bodyWrapperCache.put(bulletBody, body);
        }
    }

    @Override
    public void removeRigidBody(RigidBody body) {
        if(body == null){
            return;
        }
        if(!bodyWrapperCache.containsValue(body)){
            return;
        }
        if (body instanceof JBulletRigidBody) {
            com.bulletphysics.dynamics.RigidBody bulletBody = ((JBulletRigidBody) body).getInternal();
            world.removeRigidBody(bulletBody);
            bodyWrapperCache.remove(bulletBody);
        }
    }

    @Override
    public void setGravity(Vector3 gravity) {
        world.setGravity(new Vector3f(gravity.getX(), gravity.getY(), gravity.getZ()));

    }

    @Override
    public void addCollisionListener(CollisionListener listener) {
        this.listener.register(listener);
    }

    @Override
    public void removeCollisionListener(CollisionListener listener) {
        this.listener.unregister(listener);
    }


    @Override
    public ComputePenetrationResult computePenetration(RigidBody self, RigidBody other) {
        JBulletRigidBody jbody1 = (JBulletRigidBody) self;
        JBulletRigidBody jbody2 = (JBulletRigidBody) other;
        com.bulletphysics.dynamics.RigidBody rb1 = jbody1.getInternal();
        com.bulletphysics.dynamics.RigidBody rb2 = jbody2.getInternal();




        List<PersistentManifold> manifolds = getContactManifolds(
                world, rb1, rb2);

        if (manifolds.isEmpty()) {
            return new ComputePenetrationResultImpl(); // 无碰撞
        }

        Vector3f totalNormal = new Vector3f();
        float totalDepth = 0f;
        int contactCount = 0;

        // 遍历所有接触点
        for (PersistentManifold manifold : manifolds) {
            for (int i = 0; i < manifold.getNumContacts(); i++) {
                ManifoldPoint contact = manifold.getContactPoint(i);

                // 检查有效接触点（负距离表示穿透）
                if (contact.getDistance() < 0) {
                    Vector3f normal;
                    normal = contact.normalWorldOnB;

                    // 确保法线方向正确（从other指向胶囊体）
                    if (manifold.getBody0() != rb1) {
                        normal.negate();
                    }

                    totalNormal.add(normal);
                    totalDepth += contact.getDistance(); // 距离为负值
                    contactCount++;
                }
            }
        }

        if (contactCount == 0) {
            return new ComputePenetrationResultImpl();  // 无有效接触点
        }

        // 计算平均穿透方向和深度
        totalNormal.scale(1f / contactCount);
        totalDepth /= contactCount;

        totalNormal.normalize();
        var direction = JBulletUtils.convert(totalNormal);
//        JBulletVector3 direction = new JBulletVector3(totalNormal);
        // 输出结果（注意：JBullet中穿透深度为负值）
       var distance = -totalDepth; // 转换为正数表示穿透深度

        return new ComputePenetrationResultImpl(true, direction, distance);
    }

    /**
     * 获取两个 物体间的接触流形
     */
    private static List<PersistentManifold> getContactManifolds(
            CollisionWorld world,
            CollisionObject objA,
            CollisionObject objB) {

        List<PersistentManifold> result = new ArrayList<>();

        // 从碰撞世界获取所有持久流形
        int numManifolds = world.getDispatcher().getNumManifolds();

        for (int i = 0; i < numManifolds; i++) {
            PersistentManifold manifold = world.getDispatcher().getManifoldByIndexInternal(i);

            // 检查是否与目标物体相关
            CollisionObject body0 = (CollisionObject) manifold.getBody0();
            CollisionObject body1 = (CollisionObject) manifold.getBody1();

            if ((body0 == objA && body1 == objB) ||
                    (body0 == objB && body1 == objA)) {
                result.add(manifold);
            }
        }
        return result;
    }



    @Override
    public RaycastResult rayTest(Vector3 from, Vector3 to) {
        var jfrom = Converter.convert(from);
        var jto = Converter.convert(to);
        var cb = new CollisionWorld.ClosestRayResultCallback(jfrom, jto);
        world.rayTest(jfrom, jto, cb);
        if(cb.hasHit()){

            var hitPoint = new Vector3Impl(
                    cb.hitPointWorld.x,
                    cb.hitPointWorld.y,
                    cb.hitPointWorld.z);
            var hitNormal = new Vector3Impl(
                    cb.hitNormalWorld.x,
                    cb.hitNormalWorld.y,
                    cb.hitNormalWorld.z
            );

            float hitFraction = cb.closestHitFraction; // 不知道有什么用
            RigidBody body = null;
            if(cb.collisionObject != null){
                body = new JBulletRigidBody((com.bulletphysics.dynamics.RigidBody) cb.collisionObject);
            }
            return new RaycastResultImpl(body, hitPoint, hitNormal);
        }

        return new RaycastResultImpl();
    }

    @Override
    public RaycastResult[] rayTestAll(Vector3 from, Vector3 to) {
        var jfrom = Converter.convert(from);
        var jto = Converter.convert(to);

        AllRayResultCallback cb = new AllRayResultCallback(jfrom, jto);
        world.rayTest(jfrom, jto, cb);

        return cb.results.toArray(new RaycastResult[0]);
    }

    @Override
    public RaycastResult sweepTest(CapsuleModel shapeModel, Transform from, Transform to) {
        ConvexShape capsuleShape = convertCapsule(shapeModel);
        return doSweepTest(from, to, capsuleShape);
    }

    @Override
    public RaycastResult sweepTest(SphereModel shapeModel, Transform from, Transform to) {
        ConvexShape capsuleShape = convertSphere(shapeModel);
        return doSweepTest(from, to, capsuleShape);
    }

    @Override
    public RaycastResult sweepTest(BoxModel shapeModel, Transform from, Transform to) {
        ConvexShape capsuleShape = convertBox(shapeModel);
        return doSweepTest(from, to, capsuleShape);
    }

    @Override
    public RaycastResult[] sweepTestAll(CapsuleModel shapeModel, Transform from, Transform to) {
        ConvexShape capsuleShape = convertCapsule(shapeModel);
        return doSweepTestAll(from, to, capsuleShape);
    }

    @Override
    public RaycastResult[] sweepTestAll(SphereModel shapeModel, Transform from, Transform to) {
        ConvexShape capsuleShape = convertSphere(shapeModel);
        return doSweepTestAll(from, to, capsuleShape);
    }

    @Override
    public RaycastResult[] sweepTestAll(BoxModel shapeModel, Transform from, Transform to) {
        ConvexShape capsuleShape = convertBox(shapeModel);
        return doSweepTestAll(from, to, capsuleShape);
    }

    private RaycastResult[] doSweepTestAll(Transform from, Transform to, ConvexShape capsuleShape) {
        var jfrom = Converter.convert(from);
        var jto = Converter.convert(to);

        AllConvexResultCallback cb = new AllConvexResultCallback();
        world.convexSweepTest(capsuleShape, jfrom, jto, cb);

        return cb.results.toArray(new RaycastResult[0]);
    }

    private RaycastResult doSweepTest(Transform from, Transform to, ConvexShape convexShape) {
        var jfrom = Converter.convert(from);
        var jto = Converter.convert(to);
        var cb = new CollisionWorld.ClosestConvexResultCallback(jfrom.origin, jto.origin);
        world.convexSweepTest(convexShape, jfrom, jto, cb);
        if(cb.hasHit()){
            var hitPoint = new Vector3Impl(
                    cb.hitPointWorld.x,
                    cb.hitPointWorld.y,
                    cb.hitPointWorld.z
            );
            var hitNormal = new Vector3Impl(
                    cb.hitNormalWorld.x,
                    cb.hitNormalWorld.y,
                    cb.hitNormalWorld.z
            );
            float hitFraction = cb.closestHitFraction;
            RigidBody body = null;
            if(cb.hitCollisionObject != null){
                body = new JBulletRigidBody((com.bulletphysics.dynamics.RigidBody) cb.hitCollisionObject);
            }
            return new RaycastResultImpl( body, hitPoint, hitNormal);
        }
        return new RaycastResultImpl();
    }

    @Override
    public RigidBody[] overlap(SphereModel shapeModel, Transform transform) {
        // 将SphereModel和Transform转换为JBullet的CollisionShape和Transform
        CollisionShape sphereShape = convertSphere(shapeModel);
        return doOverlapTest(transform, sphereShape);
    }

    @Override
    public RigidBody[] overlap(CapsuleModel shapeModel, Transform transform) {
        CollisionShape sphereShape = convertCapsule(shapeModel);
        return doOverlapTest(transform, sphereShape);
    }

    private RigidBody[] doOverlapTest(Transform transform, CollisionShape sphereShape) {
        var jTransform = Converter.convert(transform);

        List<RigidBody> overlappingBodies = new ArrayList<>();

        // 构造一个代表查询球体的CollisionObject
        CollisionObject sphereObj = new CollisionObject();
        sphereObj.setCollisionShape(sphereShape);
        sphereObj.setWorldTransform(jTransform);

        // 遍历世界中的所有刚体，判断是否与给定球体重叠
        int numCollisionObjects = world.getNumCollisionObjects();
        for (int i = 0; i < numCollisionObjects; i++) {
            CollisionObject obj = world.getCollisionObjectArray().getQuick(i);

            // 跳过静态物体或ghost object等（可根据需要调整）
            if (!(obj instanceof com.bulletphysics.dynamics.RigidBody)) continue;

            com.bulletphysics.dynamics.RigidBody jBody = (com.bulletphysics.dynamics.RigidBody) obj;

            // 跳过自己（如果有必要）
            if (obj == sphereObj) continue;

            CollisionShape otherShape = jBody.getCollisionShape();
            com.bulletphysics.linearmath.Transform otherTransform = new com.bulletphysics.linearmath.Transform();
            jBody.getMotionState().getWorldTransform(otherTransform);

            // 使用Dispatcher进行碰撞检测
            // 这里我们直接用dispatcher的findAlgorithm和processCollision进行检测
            var dispatcher = world.getDispatcher();
            CollisionAlgorithm algo = dispatcher.findAlgorithm(sphereObj, obj);
            if (algo == null) continue;

            ManifoldResult contactPointResult = new ManifoldResult(sphereObj, obj);
            algo.processCollision(sphereObj, obj, world.getDispatchInfo(), contactPointResult);

            // 检查是否有接触点
            boolean hasContact = false;
            int numManifolds = dispatcher.getNumManifolds();
            for (int m = 0; m < numManifolds; m++) {
                PersistentManifold manifold = dispatcher.getManifoldByIndexInternal(m);
                // manifold.getBody0()和getBody1()返回的就是CollisionObject
                if ((manifold.getBody0() == sphereObj && manifold.getBody1() == obj) ||
                    (manifold.getBody1() == sphereObj && manifold.getBody0() == obj)) {
                    if (manifold.getNumContacts() > 0) {
                        hasContact = true;
                        break;
                    }
                }
            }

            // 清理算法对象，防止内存泄漏
            algo.destroy();

            if (hasContact) {
                // 包装为API的RigidBody
                RigidBody body = bodyWrapperCache.computeIfAbsent(jBody, JBulletRigidBody::new);
                overlappingBodies.add(body);
            }
        }

        return overlappingBodies.toArray(new RigidBody[0]);
    }


    private class InternalCollisionCallback extends InternalTickCallback {
        private final Map<CollisionPair, Collision> collisionPairs = new HashMap<>();

        private void process(Map<CollisionPair, Collision> currentCollisions) {
            Set<CollisionPair> currentFrameCollisionPairs = new HashSet<>();
            for (var collisionEntry : currentCollisions.entrySet()) {
                var collisionPair = collisionEntry.getKey();
                var collision = collisionEntry.getValue();
                currentFrameCollisionPairs.add(collisionPair);

                if (!collisionPairs.containsKey(collisionPair)) {
                    triggerCollisionEvent(collisionPair, collision, CollisionType.Enter);
                    collisionPairs.put(collisionPair, collision);
                } else {
                    triggerCollisionEvent(collisionPair, collision, CollisionType.Stay);
                    collisionPairs.put(collisionPair, collision);
                }
            }

            for (var entry : collisionPairs.entrySet()) {
                var collisionPair = entry.getKey();
                var collision = entry.getValue();

                if (!currentFrameCollisionPairs.contains(collisionPair)) {
                    triggerCollisionEvent(collisionPair, collision, CollisionType.Exit);
                }
            }

        }

        private enum CollisionType {
            Enter, Stay, Exit
        }

        private void triggerCollisionEvent(CollisionPair pair, Collision collision, CollisionType type) {
            switch (type) {
                case Enter -> listener.onCollisionEnter(collision);
                case Exit -> listener.onCollisionExit(collision);
                case Stay -> listener.onCollisionStay(collision);
            }
        }

        @Override
        public void internalTick(DynamicsWorld dynamicsWorld, float v) {
            int numManifolds = dynamicsWorld.getDispatcher().getNumManifolds();
            Map<CollisionPair, Collision> collisionInfos = new HashMap<>();
            for (int i = 0; i < numManifolds; i++) {
                PersistentManifold contactManifold = dynamicsWorld.getDispatcher().getManifoldByIndexInternal(i);
                CollisionObject objA = (CollisionObject) contactManifold.getBody0();
                CollisionObject objB = (CollisionObject) contactManifold.getBody1();

                RigidBody bodyA = bodyWrapperCache.get(objA);
                RigidBody bodyB = bodyWrapperCache.get(objB);
                if (objA == null || objB == null) {
                    continue;
                }

                // 遍历每个接触点
                int numContacts = contactManifold.getNumContacts();
                for (int j = 0; j < numContacts; j++) {
                    ManifoldPoint contactPoint = contactManifold.getContactPoint(j);
                    if (contactPoint.getDistance() < 0f) {
                        var ptA = contactPoint.positionWorldOnA;
                        var ptB = contactPoint.positionWorldOnB;
                        var point = new Vector3Impl(
                                (ptA.x + ptB.x) / 2f,
                                (ptA.y + ptB.y) / 2f,
                                (ptA.z + ptB.z) / 2f
                        );
                        var normal = JBulletUtils.convert(contactPoint.normalWorldOnB);
                        var depth = -contactPoint.getDistance();

                        var collision = new CollisionImpl(
                                bodyA, bodyB,
                                point, normal, depth
                        );

                        collisionInfos.put(new CollisionPair(bodyA, bodyB), collision);
                    }
                }
            }

            process(collisionInfos);
        }


    }

    private class AllRayResultCallback extends CollisionWorld.RayResultCallback
    {
        public final Vector3f rayFromWorld = new Vector3f();
        public final Vector3f rayToWorld = new Vector3f();

        List<RaycastResult> results = new ArrayList<>();
        public AllRayResultCallback(Vector3f rayFromWorld, Vector3f rayToWorld){
            this.rayFromWorld.set(rayFromWorld);
            this.rayToWorld.set(rayToWorld);
        }

        @Override
        public float addSingleResult(CollisionWorld.LocalRayResult rayResult, boolean normalInWorldSpace) {
            RigidBody body = null;
            if (rayResult.collisionObject != null) {
                body = bodyWrapperCache.get((com.bulletphysics.dynamics.RigidBody) rayResult.collisionObject);
            }
            Vector3f hitPointWorld = new Vector3f();
            VectorUtil.setInterpolate3(hitPointWorld, this.rayFromWorld, this.rayToWorld, rayResult.hitFraction);

            /// convexResult.hitPointLocal 就是 hitPointWorld
            var hitPoint = JBulletUtils.convert(hitPointWorld);


            Vector3f hitNormalWorld = new Vector3f();
            if (normalInWorldSpace) {
                hitNormalWorld.set(rayResult.hitNormalLocal);
                if (hitNormalWorld.length() > 2.0F) {
                    System.out.println("CollisionWorld.addSingleResult world " + hitNormalWorld);
                }
            } else {
                hitNormalWorld.set(rayResult.hitNormalLocal);
                rayResult.collisionObject.getWorldTransform(new com.bulletphysics.linearmath.Transform()).basis.transform(hitNormalWorld);
                if (hitNormalWorld.length() > 2.0F) {
                    System.out.println("CollisionWorld.addSingleResult world " + hitNormalWorld);
                }
            }
            var hitNormal = JBulletUtils.convert(hitNormalWorld);

            results.add(new RaycastResultImpl( body, hitPoint, hitNormal));
            // 返回convexResult.hitFraction以继续收集所有结果
            return rayResult.hitFraction;
        }
    }

    // 使用AllConvexResultCallback收集所有碰撞
    private class AllConvexResultCallback extends CollisionWorld.ConvexResultCallback {
        List<RaycastResult> results = new ArrayList<>();

        @Override
        public float addSingleResult(CollisionWorld.LocalConvexResult convexResult, boolean normalInWorldSpace) {

            RigidBody body = null;
            if (convexResult.hitCollisionObject != null) {
                body = bodyWrapperCache.get((com.bulletphysics.dynamics.RigidBody) convexResult.hitCollisionObject);
            }

            /// convexResult.hitPointLocal 就是 hitPointWorld
            var hitPoint =new Vector3Impl(
                    convexResult.hitPointLocal.x,
                    convexResult.hitPointLocal.y,
                    convexResult.hitPointLocal.z
            );
            Vector3f hitNormalWorld = new Vector3f();

            if (normalInWorldSpace) {
                hitNormalWorld.set(convexResult.hitNormalLocal);
                if (hitNormalWorld.length() > 2.0F) {
                    System.out.println("CollisionWorld.addSingleResult world " + hitNormalWorld);
                }
            } else {
                hitNormalWorld.set(convexResult.hitNormalLocal);
                convexResult.hitCollisionObject.getWorldTransform(new com.bulletphysics.linearmath.Transform()).basis.transform(hitNormalWorld);
                if (hitNormalWorld.length() > 2.0F) {
                    System.out.println("CollisionWorld.addSingleResult world " + hitNormalWorld);
                }
            }
            var hitNormal = JBulletUtils.convert(hitNormalWorld);

            results.add(new RaycastResultImpl( body, hitPoint, hitNormal));
            // 返回convexResult.hitFraction以继续收集所有结果
            return convexResult.hitFraction;
        }
    }
}
