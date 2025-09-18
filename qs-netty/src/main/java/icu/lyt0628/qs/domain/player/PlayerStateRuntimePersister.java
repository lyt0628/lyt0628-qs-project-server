package icu.lyt0628.qs.domain.player;

import icu.lyt0628.qs.core.world.components.ObjectBehaviourBase;
import icu.lyt0628.qs.core.world.components.Transform;
import icu.lyt0628.qs.model.PlayerState;
import icu.lyt0628.qs.model.constant.Constants;
import icu.lyt0628.qs.repo.PlayerStateRepo;
import icu.lyt0628.qs.util.ModelUtils;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * 实时保存玩家状态的组件， 这因该是 Client 级别的组件才对
 */
@Component
@Scope("prototype")
public class PlayerStateRuntimePersister extends ObjectBehaviourBase {
    private final PlayerStateRepo playerStateRepo;
    public PlayerStateRuntimePersister(PlayerStateRepo playerStateRepo) {
        this.playerStateRepo = playerStateRepo;
    }

    // 持久化玩家位置
    @Override
    public void update() {
        Transform transform = getGameObject().getTransform();
        // TODO: 放到 消息队列分流
        playerStateRepo.save(
                new PlayerState(Constants.PLAYER_ID_LYT0628,
                        new icu.lyt0628.qs.model.math.Transform(
                                ModelUtils.convert(transform.getPosition()),
                                ModelUtils.convert(transform.getRotation())))).subscribe();
    }
}
