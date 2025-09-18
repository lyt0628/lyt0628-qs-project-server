package icu.lyt0628.qs.domain.story;

import icu.lyt0628.qs.client.spawn.GameEntityManager;
import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.core.world.components.KinematicCharacterController;
import icu.lyt0628.qs.core.world.components.Transform;
import icu.lyt0628.qs.system.StorySystem2;
import icu.lyt0628.qs.util.ModelUtils;
import reactor.core.publisher.Mono;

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
    private final List<String> controlEntities;

    private final StorySystem2 storySystem2;
    protected AbstractStoryPoint(Map<String, icu.lyt0628.qs.model.math.Transform> initTransform, Map<String, icu.lyt0628.qs.model.math.Transform> finalTransform, List<String> controlEntities, StorySystem2 storySystem2) {
        this.initTransform = initTransform;
        this.finalTransform = finalTransform;
        this.controlEntities = controlEntities;
        this.storySystem2 = storySystem2;
    }

    @Override
    public Mono<Void> entry(StoryPointContext context) {
        // 刷新实体spawn

        return Mono.defer(()->{
            Entity client = context.getClient();
            GameEntityManager entityManager = client.getComponent(GameEntityManager.class);


           // 规范实体位置
           initTransform.forEach((entityId, transform)->{
               var go = entityManager.getGameObject(entityId);
               Transform trans = go.getTransform();
               trans.setPosition(ModelUtils.convert(transform.getPos()));
               trans.setRotation(ModelUtils.convert(transform.getRot()));
           });

           // 更新故事控制实体
           return storySystem2.updateControlEntities(client, context.getEventId(), controlEntities);
       });
    }

    @Override
    public Mono<Void> exit(StoryPointContext context) {

        return Mono.fromRunnable(()->{
            Entity client = context.getClient();
            GameEntityManager entityManager = client.getComponent(GameEntityManager.class);

            // 规范实体位置
            finalTransform.forEach((entityId, transform)->{
                var go = entityManager.getGameObject(entityId);
                Transform trans = go.getTransform();
                trans.setPosition(ModelUtils.convert(transform.getPos()));
                trans.setRotation(ModelUtils.convert(transform.getRot()));
                // 这个设置是具体有限的，没必要封装，utilize 就好
                if(go.containsComponent(KinematicCharacterController.class)){
                    KinematicCharacterController characterController = go.getComponent(KinematicCharacterController.class);
                    characterController.setCurrentPosition(trans.getPosition());
                }
            });
        });
    }

}
