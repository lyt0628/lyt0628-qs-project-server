package top.kzre.negame.game.player.requesthandler;

import icu.lyt0628.qs.core.service.player.PlayerInventoryService;
import icu.lyt0628.qs.proto.model.item.v2.ItemStack;
import icu.lyt0628.qs.proto.model.player.v2.InventorySnapshot;
import icu.lyt0628.qs.proto.msg.player.v2.InventorySnapshotResp;
import org.apache.commons.lang3.StringUtils;
import reactor.core.publisher.Mono;
import top.kzre.neframework.common.Empty;
import top.kzre.neframework.config.RequestMapping;
import top.kzre.neframework.core.Entity;
import top.kzre.neframework.network.MessageMapper;
import top.kzre.neframework.network.RequestContext;
import top.kzre.neframework.network.RequestHandler;
import top.kzre.neframework.network.SessionAttrKeys;
import top.kzre.negame.abstraction.player.Player;
import top.kzre.negame.abstraction.player.PlayerSession;
import top.kzre.negame.net.util.SimpleProtoOutMessageMapper;

import java.util.Optional;

@RequestMapping(path = "cs/inventory/get", mapperClass = SimpleProtoOutMessageMapper.class)
public class PlayerInventoryRequestHandler implements RequestHandler<Empty, InventorySnapshotResp> {
    private final PlayerInventoryService playerInventoryService;

    public PlayerInventoryRequestHandler(PlayerInventoryService playerInventoryService) {
        this.playerInventoryService = playerInventoryService;
    }

    @Override
    public Mono<InventorySnapshotResp> handle(Empty msg, RequestContext context) {
        Optional<Entity> client = context.getSession().attr(SessionAttrKeys.CLIENT).get();
        if(client.isEmpty()){
            return Mono.error(new IllegalStateException("客户端不存在"));
        }
        Entity entity = client.get();
        Optional<Player> player = entity.requireComponent(PlayerSession.class).player();
        if(player.isEmpty()){
            return Mono.error(new IllegalStateException("玩家数据不存在"));
        }
        Player player1 = player.get();
        String playerId = player1.getPlayerId();
        if(StringUtils.isBlank(playerId)){
            return Mono.error(new IllegalStateException("玩家数据不存在"));
        }
//        playerInventoryService.getAllItemStacks(playerId)
//                .collectList()
//                .flatMap(itemStacks -> {
//                   InventorySnapshotResp.newBuilder()
//                           .setInventory(InventorySnapshot.newBuilder()
//                                   .addItems(itemStacks.stream().map(itemStack -> ItemStack.newBuilder()
//                                           .build()))
//                                   .build())
//                });
                return Mono.empty();

    }


}
