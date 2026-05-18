//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.dto.PlayerInventoryReqDto;
//import icu.lyt0628.qs.api.dto.PlayerInventoryRespDto;
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.api.util.DtoUtils;
//import icu.lyt0628.qs.core.model.ItemStack;
//import icu.lyt0628.qs.core.service.player.PlayerInventoryService;
//import icu.lyt0628.qs.model.item.ItemType;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import icu.lyt0628.qs.proto.model.player.v1.PlayerInventory;
//import icu.lyt0628.qs.proto.model.player.v1.PlayerInventoryItem;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//import top.kzre.negame.util.ClientEntityUtils;
//
//import java.util.List;
//import java.util.Optional;
//
///**
// * 获取玩家仓库的所有物品的摘要数据
// */
//@Controller
//public class OldPlayerInventoryRequestHandler implements RequestHandler<PlayerInventoryReqDto, PlayerInventoryRespDto> {
//    private final PlayerInventoryService playerInventoryService;
//
//    public OldPlayerInventoryRequestHandler(PlayerInventoryService playerInventoryService) {
//        this.playerInventoryService = playerInventoryService;
//    }
//
//    @Override
//    public Mono<PlayerInventoryRespDto> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        Optional<String> playerIdOpt = ClientEntityUtils.findPlayerId(requestContext.getClient());
//        if(playerIdOpt.isEmpty()){
//            return Mono.error(new IllegalStateException());
//        }
//        String playerId = playerIdOpt.get();
//        return playerInventoryService.getAllItemStacks(playerId)
//                .collectList()
//                .map(PlayerInventoryRespDto::new);
//    }
//
//    private static final PlayerInventoryRequestMessageConvertor convertor = new PlayerInventoryRequestMessageConvertor();
//    @Override
//    public GameMessageConvertor<PlayerInventoryReqDto, PlayerInventoryRespDto> getConvertor() {
//        return convertor;
//    }
//
//    private static class PlayerInventoryRequestMessageConvertor implements GameMessageConvertor<PlayerInventoryReqDto, PlayerInventoryRespDto>
//    {
//        @Override
//        public PlayerInventoryReqDto convert(GameReq gameReq) {
//            return new PlayerInventoryReqDto();
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            PlayerInventoryRespDto data = (PlayerInventoryRespDto) domain;
//            PlayerInventory.Builder inventoryBuilder = PlayerInventory.newBuilder();
//            List<ItemStack> items = data.getItems();
//            for (ItemStack item : items) {
//                if(item.itemType() == ItemType.ARMOR){
//                    inventoryBuilder.addPlayerInventoryItems(PlayerInventoryItem.newBuilder()
//                            .setId(item.itemId())
//                            .setClassId(item.classId())
//                            .setType(DtoUtils.convert(item.itemType()))
//                            .setAmount(item.amount())
//                                    .setArmorSlot(DtoUtils.convert(item.armorSlot()))
//                            .build());
//                }else {
//                    inventoryBuilder.addPlayerInventoryItems(PlayerInventoryItem.newBuilder()
//                            .setId(item.itemId())
//                            .setClassId(item.classId())
//                            .setType(DtoUtils.convert(item.itemType()))
//                            .setAmount(item.amount())
//                            .build());
//                }
//            }
//            builder.setPlayerInventory(inventoryBuilder.build());
//            return builder;
//        }
//    }
//}
