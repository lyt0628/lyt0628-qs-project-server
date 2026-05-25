package icu.lyt0628.qs.core.domain.story;

import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.util.Vector3Utils;
import icu.lyt0628.qs.model.constant.Constants;
import icu.lyt0628.qs.model.math.Transform;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.neframework.engine.GameObject;
import top.kzre.negame.world.spawn.EntityManager;

import java.util.List;
import java.util.Map;

/**
 * 直到玩家进入某一范围后完成的故事点
 * 如果是 过场故事点就是
 * 进入，取消位置同步，
 * 退出，设置退出位置
 */
public class UntilPositionStoryPoint extends AbstractStoryPoint {
    private final Vector3 position;
    private final float distance;

    protected UntilPositionStoryPoint(Map<String, Transform> initTransform, Map<String, Transform> finalTransform, List<String> controlEntities, Vector3 position, float distance) {
        super(initTransform, finalTransform, controlEntities);
        this.position = position;
        this.distance = distance;
    }


    @Override
    public Mono<Boolean> verifyComplete(StoryPointContext context) {
        return Mono.defer(() -> {
            Entity client = context.getClient();
            EntityManager entityManager = client.requireComponent(EntityManager.class);
            GameObject go = entityManager.getEntityx(Constants.PLAYER_ENTITY_ID);
            if (go == null) {
                return Mono.just(false);
            }
            Vector3 current = go.getTransform().getPosition();
            return Mono.just(Vector3Utils.distance(current, position) < distance);
        });
    }
}
