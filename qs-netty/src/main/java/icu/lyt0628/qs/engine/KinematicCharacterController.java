package icu.lyt0628.qs.engine;

import icu.lyt0628.physics.api.PhysicWorld;
import icu.lyt0628.physics.api.Transform;
import icu.lyt0628.physics.api.TransformImpl;
import icu.lyt0628.physics.api.collision.RaycastResult;
import icu.lyt0628.physics.api.collision.SceneQuery;
import icu.lyt0628.physics.api.collision.shape.CapsuleModelImpl;
import icu.lyt0628.physics.api.math.QuaternionImpl;
import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.math.Vector3Impl;
import icu.lyt0628.physics.api.rigid.RigidBody;
import icu.lyt0628.physics.api.rigid.RigidBodyDescImpl;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Objects;

/**
 * 动力学的角色控制系统，行为与Unity的KinematicCharacterController一致
 *
 * 角色控制时候，忽略来自自身 go 的碰撞体. 通过判断
 */
@Slf4j
@Component
@Scope("prototype")
public class KinematicCharacterController extends ObjectBehaviourBase {
    // 公共参数
    public Vector3 upAxis = Vector3Impl.up;
    private boolean touchingContact;
    private boolean useMoveDirection;
    private Vector3 moveDirection;
    private Vector3 normalizedMoveDirection;
    private float velocityTimeInterval;
    @Getter @Setter
    public float margin = 0.02f;
    @Getter @Setter
    public float gravity = 9.8f;
    @Getter @Setter
    public float fallGravity = 20f;
    @Getter @Setter
    public float jumpSpeed = 10.0f;
    @Getter @Setter
    public float initFallSpeed = 1f;
    @Getter @Setter
    public float fallSpeed = 55.0f;
    @Getter @Setter
    public float stepHeight = 0.2f;
    @Getter @Setter
    public float height = 2f;
    @Getter @Setter
    public float radius = 0.5f;

    // 状态参数
    private float verticalSpeed;
    private float verticalDelta;
    private boolean isGrounded;
    private Vector3 currentPosition;
    private Vector3 targetPosition;
    private float currentStepOffset;

    private RigidBody rigidBody;


    public KinematicCharacterController() {
        upAxis = Vector3Impl.up;
        moveDirection = Vector3Impl.zero;
        useMoveDirection = true;
        velocityTimeInterval = 0f;
        verticalSpeed = 0f;
        verticalDelta = 0f;
        currentPosition = Vector3Impl.zero;
        targetPosition = Vector3Impl.zero;
        currentStepOffset = 0f;
    }

    public void setMoveDirection(Vector3 walkDirection) {
        useMoveDirection = true;
        moveDirection = walkDirection;
        normalizedMoveDirection = walkDirection.normalized();
    }
    public void setVelocityForTimeInterval(Vector3 velocity, float timeInterval)
    {
        this.useMoveDirection = false;
        this.moveDirection = velocity;
        this.normalizedMoveDirection = this.moveDirection.normalized();
        this.velocityTimeInterval = timeInterval;
    }

    public void setCurrentPosition(Vector3 position){
        this.currentPosition = position;
    }

    public boolean isGrounded() {
        return verticalDelta == 0f && verticalSpeed == 0f;
    }

    public void setJumpSpeed(float jumpSpeed) {
        this.jumpSpeed = jumpSpeed;
    }

    public void jump() {
        verticalSpeed = jumpSpeed;
    }

    @Override
    public void start() {
        GameWorld world = getGameObject().getWorld();
        var transformComp = getGameObject().getTransform();
        CapsuleModelImpl capsuleModel = new CapsuleModelImpl(radius, height);
        RigidBodyDescImpl bodyDesc = new RigidBodyDescImpl(
                capsuleModel,
                new TransformImpl(transformComp.getPosition().add(upAxis.scale(0.5f*height + radius))),
                0f, 0f, 0f, getGameObject(),
                1, -1
        );
        rigidBody = world.getWorld().createRigidBody(bodyDesc);
        rigidBody.setKinematic(true);
        currentPosition = transformComp.getPosition();
        targetPosition = currentPosition;
    }

    @Override
    public void update() {
        if(rigidBody == null){
            return;
        }
        GameWorld world = getGameObject().getWorld();

        preStep(world);
        playerStep(world.getDeltaTime(), world.getWorld().getScene());
    }

    private void preStep(GameWorld world) {
        currentPosition = getGameObject().getTransform().getPosition(); // 自然应用外部设置的位置

        int nLoop = 0;
        while (resolvePenetration(world)) {
            nLoop++;
            touchingContact = true;
            if (nLoop > 4) {
                break;
            }
        }
        targetPosition = currentPosition;

        applyCurrentPosition();
    }

    private boolean resolvePenetration(GameWorld gameWorld) {
        if(rigidBody == null){
            return true;
        }
        currentPosition = getGameObject().getTransform().getPosition();
        boolean penetration = false;
        PhysicWorld world = gameWorld.getWorld();
        SceneQuery scene = world.getScene();
        CapsuleModelImpl capsuleModel = new CapsuleModelImpl(radius + margin, height);
        RigidBody[] overlaps = scene.overlap(capsuleModel, rigidBody.getTransform()); // 不会触碰到 trigger


        GameObject go = getGameObject();
        if (Arrays.stream(overlaps).anyMatch(r->!Objects.equals(r.getUserData(), go))) {
            penetration = true;
        }

        for (RigidBody overlap : overlaps) {
            if (overlap == rigidBody) continue;
            var penetrationResult = world.computePenetration(rigidBody, overlap);
            if (penetrationResult.isPenetration()) {
                currentPosition = currentPosition.add(penetrationResult.getDirection().scale(penetrationResult.getDistance() + margin));
            }
        }

        applyCurrentPosition();

        return penetration;
    }

    private void playerStep(float dt, SceneQuery scene) {
        if (!useMoveDirection && velocityTimeInterval <= 0f) {
            return;
        }

        isGrounded = isGrounded();

        // 应用重力加速度
        if (verticalSpeed > 0f) {
            verticalSpeed -= gravity * dt;
        } else {
            verticalSpeed -= fallGravity * dt;
        }

        if (verticalSpeed > 0f && verticalSpeed > jumpSpeed) {
            verticalSpeed = jumpSpeed;
        }
        if (verticalSpeed < 0.0f && Math.abs(verticalSpeed) > Math.abs(fallSpeed)) {
            verticalSpeed = -Math.abs(fallSpeed);
        }
        if (verticalSpeed < 0f && Math.abs(verticalSpeed) < Math.abs(initFallSpeed)) {
            verticalSpeed = -Math.abs(initFallSpeed);
        }

        verticalDelta = verticalSpeed * dt;

        stepUp(scene);
        if (useMoveDirection) {
            stepForwardAndStrafe(moveDirection, scene);
        } else {

            float dtMoving = (dt < velocityTimeInterval) ? dt : velocityTimeInterval;
            velocityTimeInterval -= dt;
            Vector3 movement = moveDirection.scale(dtMoving);
            stepForwardAndStrafe(movement, scene);
        }
        stepDown(scene, dt);

        applyCurrentPosition();
    }

    private void applyCurrentPosition() {
        getGameObject().getTransform().setPosition(currentPosition);
        rigidBody.setTransform(rigidBody.getTransform().withPosition(currentPosition.add(upAxis.scale(0.5f * height))));
    }


    private void stepUp(SceneQuery scene) {
        Vector3 start;
        Vector3 end;
        targetPosition = currentPosition.add(upAxis.scale(stepHeight + (verticalDelta > 0.0f ? verticalDelta : 0.0f)));
        start = currentPosition.add(upAxis.scale(margin));
        end = targetPosition;


        CapsuleModelImpl capsuleModel = new CapsuleModelImpl(radius + margin, height);
        Transform transformFrom = new TransformImpl(start.add(upAxis.scale(0.5f * height + radius)), QuaternionImpl.identity, Vector3Impl.one);
        Transform transformTo = new TransformImpl(end.add(upAxis.scale(0.5f * height + radius)), QuaternionImpl.identity, Vector3Impl.one);
        RaycastResult[] raycastResults = scene.sweepTestAll(capsuleModel, transformFrom, transformTo);

        GameObject go = getGameObject();
        if (Arrays.stream(raycastResults).anyMatch(r->!Objects.equals(r.getRigidBody().getUserData(), go))) {
            RaycastResult hitInfo = null;
            float minDist = Float.MAX_VALUE;
            for (RaycastResult result : raycastResults) {
                if (result.getRigidBody().getUserData() != getGameObject()) {
                    float distance = start.distance(result.getPoint());
                    if (distance < minDist) {
                        minDist = distance;
                        hitInfo = result;
                    }
                }
            }
            var fraction =  Math.min(1, minDist / start.distance(end));
            currentPosition = currentPosition.add(end.sub(start).scale(fraction));
            currentStepOffset = stepHeight * fraction;
            verticalDelta = 0f;
            verticalSpeed = 0f;
        } else {
            currentStepOffset = stepHeight;
            currentPosition = targetPosition;
        }
    }

    private void stepForwardAndStrafe(Vector3 movement,SceneQuery scene) {
        targetPosition = currentPosition.add(movement);

        float fraction = 1.0f;
        int maxIter = 10;
        while (fraction > 0.01f && maxIter-- > 0) {
            Vector3 start = currentPosition;
            Vector3 end = targetPosition;


            CapsuleModelImpl capsuleModel = new CapsuleModelImpl(radius + margin, height);
            Transform transformFrom = new TransformImpl(start.add(upAxis.scale(0.5f * height + radius)));
            Transform transformTo = new TransformImpl(end.add(upAxis.scale(0.5f * height + radius)));
            RaycastResult[] raycastResults = scene.sweepTestAll(capsuleModel, transformFrom, transformTo);

            GameObject go = getGameObject();
            if (Arrays.stream(raycastResults).anyMatch(r->!Objects.equals(r.getRigidBody().getUserData(), go))) {
                RaycastResult hitInfo = null;
                float minDist = Float.MAX_VALUE;
                for (RaycastResult result : raycastResults) {
                    if (result.getRigidBody().getUserData() != getGameObject()) {
                        float distance = start.distance(result.getPoint());
                        if (distance < minDist) {
                            minDist = distance;
                            hitInfo = result;
                        }
                    }
                }
                assert hitInfo != null;
                fraction = Math.min(1, minDist / start.distance(end));
                UpdateTargetPositionByCollisionNormal(hitInfo.getNormal(), 1f);

                Vector3 currentDir = targetPosition.sub(currentPosition);
                float currentDist = currentDir.magnitude();
                if (currentDist > 1.19209290e-07f) {
                    currentDir = currentDir.normalized();
                    if (currentDir.dot(normalizedMoveDirection) <= 0.0f) {
                        break;
                    }
                }

            } else {
                currentPosition = targetPosition;
            }
        }
    }

    private void UpdateTargetPositionByCollisionNormal(Vector3 hitNormal, float normalMag) {
        Vector3 movement = targetPosition.sub(currentPosition);
        float distance = movement.magnitude();
        if (distance > 1.19209290e-07f) {
            movement = movement.normalized();
            Vector3 reflectDir = ComputeReflectionDirection(movement, hitNormal).normalized();
            Vector3 parallelComponent = parallelComponent(hitNormal, reflectDir);
            Vector3 perpindicularComponent = perpindicularComponent(reflectDir, hitNormal);
            if (normalMag != 0.0f) {
                targetPosition = currentPosition.add(perpindicularComponent.scale(distance * normalMag));
            }
        }
    }

    private static Vector3 parallelComponent(Vector3 hitNormal, Vector3 reflectDir) {
        return hitNormal.scale(hitNormal.dot(reflectDir));
    }

    private Vector3 perpindicularComponent(Vector3 direction, Vector3 normal) {
        Vector3 ret = parallelComponent(normal, direction);
        ret = ret.scale(-1);
        ret = ret.add(direction);
        return ret;
    }

    private Vector3 ComputeReflectionDirection(Vector3 direction, Vector3 normal) {
        Vector3 ret = normal.scale(-2.0f * direction.dot(normal));
        ret = ret.add(direction);
        return ret;
    }

    private void stepDown(SceneQuery scene, float dt) {
        Vector3 start = currentPosition;
        float additionalDownStep = isGrounded ? stepHeight : 0f;
        Vector3 stepDrop = upAxis.scale(currentStepOffset + additionalDownStep);
        float downVelocity = (additionalDownStep == 0.0f && verticalSpeed < 0.0f ? -verticalSpeed : 0.0f) * dt;
        Vector3 gravityDrop = upAxis.scale(downVelocity);

        targetPosition = targetPosition.sub(stepDrop);
        targetPosition = targetPosition.sub(gravityDrop);

        Vector3 end = targetPosition;

        CapsuleModelImpl capsuleModel = new CapsuleModelImpl(radius + margin, height);
        Transform transformFrom = new TransformImpl(start.add(upAxis.scale(0.5f * height + radius)));
        Transform transformTo = new TransformImpl(end.add(upAxis.scale(0.5f * height + radius)));
        RaycastResult[] raycastResults = scene.sweepTestAll(capsuleModel, transformFrom, transformTo);
        GameObject go = getGameObject();
        if (Arrays.stream(raycastResults).anyMatch(r->!Objects.equals(r.getRigidBody().getUserData(), go))) {
            RaycastResult hitInfo = null;
            float minDist = Float.MAX_VALUE;
            for (RaycastResult result : raycastResults) {
                if (result.getRigidBody().getUserData() != getGameObject()) {
                    float distance = start.distance(result.getPoint());
                    if (distance < minDist) {
                        minDist = distance;
                        hitInfo = result;
                    }
                }
            }
            assert hitInfo != null;
            float fraction = Math.min(1, minDist / start.distance(end));
            // 这个会导致穿透，暂且取消，虽然靠不紧，但不会穿模 TODO fix
//            currentPosition = currentPosition.add(end.sub(start).scale(fraction));
            verticalSpeed = 0.0f;
            verticalDelta = 0.0f;
        } else {
            currentPosition = targetPosition;
        }
    }

    @Override
    public void onDestroy() {
        GameWorld world = getGameObject().getWorld();
        PhysicWorld physicWorld = world.getWorld();
        if (physicWorld != null) {
            physicWorld.removeRigidBody(rigidBody);
        }
    }
}
