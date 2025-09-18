package icu.lyt0628.qs.client.spawn;

import icu.lyt0628.qs.client.player.PlayerCharacterHolderBehaviour;
import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.constant.EntityTypes;
import icu.lyt0628.qs.model.constant.Constants;
import icu.lyt0628.qs.service.PlayerStateService;
import icu.lyt0628.qs.util.ModelUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

/**
 * 由 玩家的领域定义产生的 实体生成定义
 */
@Component
@Scope("prototype")
public class PlayerSpawnSource implements SpawnSource {
    private final ApplicationContext context;
    private final PlayerStateService playerStateService;

    public PlayerSpawnSource(ApplicationContext context,
                             PlayerStateService playerStateService) {
        this.context = context;
        this.playerStateService = playerStateService;
    }

    @Override
    public Flux<SpawnTask> query(SpawnContext ctx) {
//       return Flux.empty();
        Entity client = ctx.client();
        // 创建角色
        PlayerCharacterHolderBehaviour holder;
        if(!client.containsComponent(PlayerCharacterHolderBehaviour.class)){
            holder = context.getBean(PlayerCharacterHolderBehaviour.class);
            client.addComponent(holder);
        }else {
            holder = client.getComponent(PlayerCharacterHolderBehaviour.class);
        }

        holder.setCharacterEntityId(Constants.PLAYER_ENTITY_ID);
        // TODO 查询玩家初始位置
        return Flux.from(playerStateService.getPlayerTransform(Constants.PLAYER_ID_LYT0628)
                .map(transform -> new DefaultSpawnTask(
                        // 玩家的角色的实体rid 就是玩家id
                        Constants.PLAYER_ENTITY_ID, Constants.PLAYER_ID_LYT0628, "Player_Samurai",
                        ModelUtils.convert(transform.getPos()), ModelUtils.convert(transform.getRot()),
                        EntityTypes.PLAYER_CHARACTER)));
    }

    @Override
    public boolean isDirty(SpawnContext context) {
        // 玩家的spawn数据什么时候更新，
        // 玩家会产生什么实体数据， 玩家角色 和 使魔 之类的东西
        return false;
    }

}
