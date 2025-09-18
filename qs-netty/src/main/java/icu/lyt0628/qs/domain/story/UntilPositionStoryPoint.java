package icu.lyt0628.qs.domain.story;

import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.util.Vector3Utils;
import icu.lyt0628.qs.client.spawn.GameEntityManager;
import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.model.constant.Constants;
import icu.lyt0628.qs.model.math.Transform;
import icu.lyt0628.qs.system.StorySystem2;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

/**
 * 直到玩家进入某一范围后完成的故事点
 * 如果是 过场故事点就是
 * 进入，取消位置同步，
 * 退出，设置退出位置
 */
public class UntilPositionStoryPoint extends AbstractStoryPoint{
    private final Vector3 position;
    private final float distance;

    protected UntilPositionStoryPoint(Map<String, Transform> initTransform, Map<String, Transform> finalTransform, List<String> controlEntities, StorySystem2 storySystem2, Vector3 position, float distance) {
        super(initTransform, finalTransform, controlEntities, storySystem2);
        this.position = position;
        this.distance = distance;
    }


    @Override
    public Mono<Boolean> verifyComplete(StoryPointContext context) {
        return Mono.defer(()->{
            Entity client = context.getClient();
            GameEntityManager entityManager = client.getComponent(GameEntityManager.class);
            GameObject go = entityManager.getGameObject(Constants.PLAYER_ENTITY_ID);
            if(go == null){
                return Mono.just(false);
            }
            Vector3 current = go.getTransform().getPosition();
            return Mono.just(Vector3Utils.distance(current, position) < distance);
        });
    }
}
