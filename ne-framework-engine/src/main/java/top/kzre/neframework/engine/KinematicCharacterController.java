package top.kzre.neframework.engine;

import icu.lyt0628.physics.api.PhysicWorld;
import icu.lyt0628.physics.api.Transform;
import icu.lyt0628.physics.api.TransformImpl;
import icu.lyt0628.physics.api.collision.RaycastResult;
import icu.lyt0628.physics.api.collision.SceneQuery;
import icu.lyt0628.physics.api.collision.shape.CapsuleModelImpl;
import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.rigid.RigidBody;
import icu.lyt0628.physics.api.rigid.RigidBodyDescImpl;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.Objects;

/**
 * 动力学的角色控制器（Java 版，与 Unity C# 版行为对齐）。
 * <p>
 * 使用 SceneQuery 的 sweepTestAll 模拟 CapsuleCast，并通过 Margin 膨胀处理。
 * 重力逻辑与 C# 版完全一致：始终应用重力，不受移动输入影响。
 */
@Slf4j
public class KinematicCharacterController extends ObjectBehaviourBase implements CharacterController {

    // ────────── 公开参数 ──────────
    public Vector3 upAxis = Vector3.up;
    @Getter
    @Setter
    public float margin = 0.02f;
    @Getter
    @Setter
    public float gravity = 9.8f;
    @Getter
    @Setter
    public float jumpSpeed = 10.0f;
    @Getter
    @Setter
    public float initFallSpeed = 1f;
    @Getter
    @Setter
    public float fallSpeed = 55.0f;
    @Getter
    @Setter
    public float stepHeight = 0.2f;
    @Getter
    @Setter
    public float height = 2f;     // 圆柱部分高度
    @Getter
    @Setter
    public float radius = 0.5f;

    // ────────── 内部状态 ──────────
    private boolean useMoveDirection = true;
    private Vector3 moveDirection = Vector3.zero;
    private Vector3 normalizedMoveDirection = Vector3.zero;
    private float velocityTimeInterval;

    @Getter
    private float verticalSpeed;
    private float verticalDelta;
    private boolean isGrounded;
    private Vector3 currentPosition;
    private Vector3 targetPosition;
    private float currentStepOffset;

    private RigidBody rigidBody;
    // 地面接触信息（可用于后续逻辑）

    private RigidBody groundRigidBody;

    public KinematicCharacterController() {
        upAxis = Vector3.up;
        moveDirection = Vector3.zero;
        useMoveDirection = true;
        velocityTimeInterval = 0f;
        verticalSpeed = 0f;
        verticalDelta = 0f;
        currentPosition = Vector3.zero;
        targetPosition = Vector3.zero;
        currentStepOffset = 0f;
    }

    private static Vector3 parallelComponent(Vector3 hitNormal, Vector3 reflectDir) {
        return hitNormal.scale(hitNormal.dot(reflectDir));
    }

    // ────────── 公共控制接口 ──────────
    public void setMoveDirection(Vector3 walkDirection) {
        useMoveDirection = true;
        moveDirection = walkDirection;
        normalizedMoveDirection = walkDirection.normalized();
        log.debug("[KCC] setMoveDirection: {}", walkDirection);
    }

    public void setVelocityForTimeInterval(Vector3 velocity, float timeInterval) {
        this.useMoveDirection = false;
        this.moveDirection = velocity;
        this.normalizedMoveDirection = this.moveDirection.normalized();
        this.velocityTimeInterval = timeInterval;
    }

    public void setCurrentPosition(Vector3 position) {
        this.currentPosition = position;
    }

    public boolean isGrounded() {
        return verticalDelta == 0f && verticalSpeed == 0f;
    }

    @Override
    public top.kzre.neframework.engine.Transform getGroundTransform() {
        Object userData = groundRigidBody.getUserData();
        if (userData instanceof GameObject goundedGameObject) {
            return goundedGameObject.getTransform();
        } else {
            log.error("find object excluded from system object.");
        }
        return null;
    }

    public void jump() {
        verticalSpeed = jumpSpeed;
        log.debug("[KCC] jump triggered, verticalSpeed={}", verticalSpeed);
    }

//    @Override
//    public void update() {
//        float dt =  getGameObject().getWorld().getDeltaTime();
//        simulate(dt);
//    }

    // ────────── 生命周期 ──────────
    @Override
    public void start() {
        GameWorld world = getGameObject().getWorld();
        var transformComp = getGameObject().getTransform();
        CapsuleModelImpl capsuleModel = new CapsuleModelImpl(radius, height);
        RigidBodyDescImpl bodyDesc = new RigidBodyDescImpl(
                capsuleModel,
                new TransformImpl(transformComp.getPosition().add(upAxis.scale(0.5f * height + radius))),
                0f, 0f, 0f, getGameObject(),
                1, -1
        );
        rigidBody = world.getWorld().createRigidBody(bodyDesc);
        rigidBody.setKinematic(true);
        currentPosition = transformComp.getPosition();
        targetPosition = currentPosition;
        log.info("[KCC] start: gameObjectId={}, pos={}", getGameObject().getId(), currentPosition);
    }

    public void simulate(float dt) {
        if (rigidBody == null) return;
        preStep(getGameObject().getWorld());
        playerStep(dt);
    }

    private void preStep(GameWorld world) {
        currentPosition = getGameObject().getTransform().getPosition();

        int nLoop = 0;
        while (resolvePenetration(world) && nLoop < 5) {
            nLoop++;
        }
        targetPosition = currentPosition;
        applyCurrentPosition();
    }

    private boolean resolvePenetration(GameWorld gameWorld) {
        if (rigidBody == null) return true;
        currentPosition = getGameObject().getTransform().getPosition();
        boolean penetration = false;
        PhysicWorld world = gameWorld.getWorld();
        SceneQuery scene = world.getScene();
        CapsuleModelImpl capsuleModel = new CapsuleModelImpl(radius + margin, height);
        RigidBody[] overlaps = scene.overlap(capsuleModel, rigidBody.getTransform());

        GameObject go = getGameObject();
        if (Arrays.stream(overlaps).anyMatch(r -> !Objects.equals(r.getUserData(), go))) {
            penetration = true;
        }

        for (RigidBody overlap : overlaps) {
            if (overlap == rigidBody) continue;
            var penetrationResult = world.computePenetration(rigidBody, overlap);
            if (penetrationResult.isPenetration()) {
                Vector3 correction = penetrationResult.getDirection().scale(penetrationResult.getDistance() + margin);
                currentPosition = currentPosition.add(correction);
                log.debug("[KCC] penetration corrected: {}", correction);
            }
        }
        applyCurrentPosition();
        return penetration;
    }

    private void playerStep(float dt) {
        // 重力始终生效（与 C# 版本一致）
        isGrounded = isGrounded();

        if (verticalSpeed > 0f) verticalSpeed -= gravity * dt;
        else verticalSpeed -= gravity * dt;  // 注意 C# 这里上升和下落都减 gravity * dt
        if (verticalSpeed > 0f && verticalSpeed > jumpSpeed) verticalSpeed = jumpSpeed;
        if (verticalSpeed < 0.0f && Math.abs(verticalSpeed) > Math.abs(fallSpeed)) verticalSpeed = -Math.abs(fallSpeed);
        if (verticalSpeed < 0f && Math.abs(verticalSpeed) < Math.abs(initFallSpeed))
            verticalSpeed = -Math.abs(initFallSpeed);

        verticalDelta = verticalSpeed * dt;

        stepUp();


        if (useMoveDirection) {
            stepForwardAndStrafe(moveDirection);
        } else if (velocityTimeInterval > 0f) {
            float dtMoving = Math.min(dt, velocityTimeInterval);
            velocityTimeInterval -= dtMoving;
            Vector3 movement = moveDirection.scale(dtMoving);
            stepForwardAndStrafe(movement);
        }
        stepDown(dt);
        applyCurrentPosition();
    }

    // ────────── 三个独立的扫描方法 ──────────

    private void applyCurrentPosition() {
        getGameObject().getTransform().setPosition(currentPosition);
        rigidBody.setTransform(rigidBody.getTransform().withPosition(currentPosition.add(upAxis.scale(0.5f * height))));
    }

    /**
     * 向上扫描（StepUp 专用，start 已包含 margin 偏移）。
     */
    private SweepResult sweepUp(Vector3 start, Vector3 end) {
        float r = radius + margin;
        float h = height;
        Vector3 bottom = start.add(upAxis.scale(r));      // start = currentPosition + up * Margin
        Vector3 top = bottom.add(upAxis.scale(h));
        return sweepCore(bottom, top, r, start, end);
    }

    /**
     * 水平扫描（StepForwardAndStrafe 专用）。
     */
    private SweepResult sweepHorizontal(Vector3 start, Vector3 end) {
        float r = radius + margin;
        float h = height;
        Vector3 bottom = start.add(upAxis.scale(r));      // start = currentPosition
        Vector3 top = bottom.add(upAxis.scale(h));
        return sweepCore(bottom, top, r, start, end);
    }

    /**
     * 向下扫描（StepDown 专用）。
     */
    private SweepResult sweepDown(Vector3 start, Vector3 end) {
        float r = radius + margin;
        float h = height;
        Vector3 bottom = start.add(upAxis.scale(r));      // start = currentPosition
        Vector3 top = bottom.add(upAxis.scale(h));
        return sweepCore(bottom, top, r, start, end);
    }

    /**
     * 统一扫描核心：模拟 Unity 的 CapsuleCastAll。
     * 使用 Physics.scene.sweepTestAll，并过滤掉自身碰撞体。
     */
    private SweepResult sweepCore(Vector3 bottom, Vector3 top, float radius,
                                  Vector3 start, Vector3 end) {
        CapsuleModelImpl capsule = new CapsuleModelImpl(radius, (top.getY() - bottom.getY())); // 高度 = 圆柱部分
        // 胶囊体的 Transform 应该位于中心
        Vector3 center = bottom.add(top).scale(0.5f);
        Transform from = new TransformImpl(center, Quaternion.identity, Vector3.one);
        Transform to = new TransformImpl(center.add(end.sub(start)), Quaternion.identity, Vector3.one);

        RaycastResult[] hits = getGameObject().getWorld().getWorld().getScene().sweepTestAll(capsule, from, to);

        GameObject go = getGameObject();
        RaycastResult closest = null;
        float minDist = Float.MAX_VALUE;
        if (hits != null) {
            for (RaycastResult hit : hits) {
                if (Objects.equals(hit.getRigidBody().getUserData(), go)) continue;
                float dist = start.distance(hit.getPoint());
                if (dist < minDist) {
                    minDist = dist;
                    closest = hit;
                }
            }
        }
        if (closest != null) {
            float totalDist = start.distance(end);
            float fraction = totalDist > 0 ? Math.min(1f, minDist / totalDist) : 0f;
            return new SweepResult(true, fraction, closest.getNormal(), closest);
        }
        return new SweepResult(false, 1f, upAxis, null);
    }

    // ────────── 移动步骤实现 ──────────

    private void stepUp() {
        float upDelta = stepHeight + (verticalDelta > 0.0f ? verticalDelta : 0.0f);
        targetPosition = currentPosition.add(upAxis.scale(upDelta));
        Vector3 start = currentPosition.add(upAxis.scale(margin));
        SweepResult result = sweepUp(start, targetPosition);
        if (result.fraction < 1f) {
            currentPosition = currentPosition.add(targetPosition.sub(start).scale(result.fraction));
            currentStepOffset = stepHeight * result.fraction;
            verticalDelta = 0f;
            verticalSpeed = 0f;
        } else {
            currentStepOffset = stepHeight;
            currentPosition = targetPosition;
        }
    }

    private void stepForwardAndStrafe(Vector3 movement) {
        targetPosition = currentPosition.add(movement);
        float fraction = 1.0f;
        int maxIter = 10;
        while (fraction > 0.01f && maxIter-- > 0) {
            SweepResult res = sweepHorizontal(currentPosition, targetPosition);
            if (res.hit) {
                fraction = res.fraction;
                UpdateTargetPositionByCollisionNormal(res.normal, 1f);
                Vector3 currentDir = targetPosition.sub(currentPosition);
                float currentDist = currentDir.magnitude();
                if (currentDist > 1.19209290e-07f) {
                    currentDir = currentDir.normalized();
                    if (currentDir.dot(normalizedMoveDirection) <= 0.0f) break;
                }
            } else {
                currentPosition = targetPosition;
                break;
            }
        }
    }

    private void UpdateTargetPositionByCollisionNormal(Vector3 hitNormal, float normalMag) {
        Vector3 movement = targetPosition.sub(currentPosition);
        float distance = movement.magnitude();
        if (distance > 1.19209290e-07f) {
            movement = movement.normalized();
            Vector3 reflectDir = ComputeReflectionDirection(movement, hitNormal).normalized();
            Vector3 perpendicular = perpindicularComponent(reflectDir, hitNormal);
            if (normalMag != 0.0f) {
                targetPosition = currentPosition.add(perpendicular.scale(distance * normalMag));
            }
        }
    }

    private void stepDown(float dt) {
        Vector3 start = currentPosition;
        float additionalDownStep = isGrounded ? stepHeight : 0f;
        Vector3 stepDrop = upAxis.scale(currentStepOffset + additionalDownStep);
        float downVelocity = (additionalDownStep == 0.0f && verticalSpeed < 0.0f ? -verticalSpeed : 0.0f) * dt;
        Vector3 gravityDrop = upAxis.scale(downVelocity);

        targetPosition = currentPosition.sub(stepDrop).sub(gravityDrop);
        Vector3 end = targetPosition;

        SweepResult res = sweepDown(start, end);
        if (res.fraction < 1f) {
            currentPosition = start.add(end.sub(start).scale(res.fraction));
            currentPosition = currentPosition.add(res.normal.scale(margin * 0.01f)); // 微移防止穿透
            verticalSpeed = 0.0f;
            verticalDelta = 0.0f;
            groundRigidBody = res.hitInfo != null ? res.hitInfo.getRigidBody() : null;
        } else {
            currentPosition = targetPosition;
            groundRigidBody = null;
        }
    }

    // ────────── 向量工具 ──────────
    private Vector3 ComputeReflectionDirection(Vector3 direction, Vector3 normal) {
        return direction.sub(normal.scale(2.0f * direction.dot(normal)));
    }

    private Vector3 perpindicularComponent(Vector3 direction, Vector3 normal) {
        Vector3 para = parallelComponent(normal, direction);
        return direction.sub(para);
    }

    @Override
    public void onDestroy() {
        GameWorld world = getGameObject().getWorld();
        PhysicWorld physicWorld = world.getWorld();
        if (physicWorld != null && rigidBody != null) {
            physicWorld.removeRigidBody(rigidBody);
            log.info("[KCC] destroyed, rigidBody removed");
        }
    }

    // 扫描结果包装类
    private static class SweepResult {
        boolean hit;
        float fraction;
        Vector3 normal;
        RaycastResult hitInfo;

        SweepResult(boolean hit, float fraction, Vector3 normal, RaycastResult hitInfo) {
            this.hit = hit;
            this.fraction = fraction;
            this.normal = normal;
            this.hitInfo = hitInfo;
        }
    }
}