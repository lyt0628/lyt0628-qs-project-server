package icu.lyt0628.qs.core.domain.story;

import icu.lyt0628.qs.util.ModelUtils;
import lombok.Getter;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.neframework.engine.KinematicCharacterController;
import top.kzre.neframework.engine.Transform;
import top.kzre.negame.world.spawn.EntityManager;

import java.util.List;
import java.util.Map;

/**
 * TODO 客户端对服务端故事发展的请求
 * TODO 设置禁止实体的动画，并设置这么一个对话表演，在 Timeline 表演之后
 * TODO 外部实体的状态机应该准备一个状态供过场表演使用，
 */
public abstract class AbstractStoryPoint implements StoryPoint {
    private final Map<String, icu.lyt0628.qs.model.math.Transform> initTransform;
    private final Map<String, icu.lyt0628.qs.model.math.Transform> finalTransform;

    @Getter
    private final List<String> controlEntities;


    protected AbstractStoryPoint(Map<String, icu.lyt0628.qs.model.math.Transform> initTransform, Map<String, icu.lyt0628.qs.model.math.Transform> finalTransform, List<String> controlEntities) {
        this.initTransform = initTransform;
        this.finalTransform = finalTransform;
        this.controlEntities = controlEntities;

    }

    @Override
    public Mono<Void> entry(StoryPointContext context) {
        // 刷新实体spawn 不能放这里，那是基于记录的更新，这里完全没有操作

        return Mono.defer(() -> {
            Entity client = context.getClient();
            EntityManager entityManager = client.requireComponent(EntityManager.class);

            // 规范实体位置
            initTransform.forEach((entityId, transform) -> {
                var go = entityManager.getEntityx(entityId);
                Transform trans = go.getTransform();
                trans.setPosition(ModelUtils.convert(transform.getPos()));
                trans.setRotation(ModelUtils.convert(transform.getRot()));
            }); // 立即同步
            // 更新故事控制实体
            return Mono.empty();
        });
    }

    @Override
    public Mono<Void> exit(StoryPointContext context) {

        return Mono.fromRunnable(() -> {
            Entity client = context.getClient();
            EntityManager entityManager = client.requireComponent(EntityManager.class);

            // 规范实体位置
            finalTransform.forEach((entityId, transform) -> {
                var go = entityManager.getEntityx(entityId);
                Transform trans = go.getTransform();
                trans.setPosition(ModelUtils.convert(transform.getPos()));
                trans.setRotation(ModelUtils.convert(transform.getRot()));
                // 这个设置是具体有限的，没必要封装，utilize 就好
                if (go.containsComponent(KinematicCharacterController.class)) {
                    KinematicCharacterController characterController = go.requireComponent(KinematicCharacterController.class);
                    characterController.setCurrentPosition(trans.getPosition());
                }
            });
        });
    }

}
