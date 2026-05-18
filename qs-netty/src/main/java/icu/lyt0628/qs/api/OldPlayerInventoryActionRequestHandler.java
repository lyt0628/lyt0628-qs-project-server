//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.core.model.PlayerInventoryAction;
//import icu.lyt0628.qs.core.model.PlayerInventoryActionModel;
//import icu.lyt0628.qs.core.model.PlayerInventoryActionResultModel;
//import icu.lyt0628.qs.core.service.player.PlayerInventoryActionService;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import icu.lyt0628.qs.proto.msg.v1.CsPlayerInventoryAction;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//import top.kzre.neframework.core.Entity;
//
//@Slf4j
//@Controller
//public class OldPlayerInventoryActionRequestHandler
//        implements RequestHandler<PlayerInventoryActionModel, PlayerInventoryActionResultModel> {
//
//    private final PlayerInventoryActionService inventoryActionService;
//    private static final PlayerInventoryActionMessageConvertor CONVERTOR = new PlayerInventoryActionMessageConvertor();
//
//    public OldPlayerInventoryActionRequestHandler(PlayerInventoryActionService inventoryActionService) {
//        this.inventoryActionService = inventoryActionService;
//    }
//
//    @Override
//    public Mono<PlayerInventoryActionResultModel> handle(Object domain, RequestContext requestContext,
//                                                         ResponseContext responseContext) {
//        PlayerInventoryActionModel data = (PlayerInventoryActionModel) domain;
//        Entity client = requestContext.getClient();
//
//        log.info("[InventoryAction] Handling action: {}, itemId: {}, amount: {}, client: {}",
//                data.action(), data.itemId(), data.amount(), client.getId());
//
//        try {
//            if (data.action() == PlayerInventoryAction.USE_PROP) {
//                log.debug("[InventoryAction] Processing USE_PROP for itemId: {}", data.itemId());
//                return inventoryActionService.useProp(client, data.itemId())
//                        .doOnSuccess(v -> log.info("[InventoryAction] USE_PROP successful for itemId: {}", data.itemId()))
//                        .doOnError(e -> log.error("[InventoryAction] USE_PROP failed for itemId: {}", data.itemId(), e))
//                        .thenReturn(new PlayerInventoryActionResultModel());
//            }
//            else if (data.action() == PlayerInventoryAction.DROP_ITEM) {
//                log.debug("[InventoryAction] Processing DROP_ITEM for itemId: {}, amount: {}", data.itemId(), data.amount());
//                return inventoryActionService.dropItem(client, data.itemId(), data.amount())
//                        .doOnSuccess(v -> log.info("[InventoryAction] DROP_ITEM successful for itemId: {}, amount: {}",
//                                data.itemId(), data.amount()))
//                        .doOnError(e -> log.error("[InventoryAction] DROP_ITEM failed for itemId: {}, amount: {}",
//                                data.itemId(), data.amount(), e))
//                        .thenReturn(new PlayerInventoryActionResultModel());
//            }
//            else {
//                log.warn("[InventoryAction] Unsupported action: {}", data.action());
//                return Mono.error(new UnsupportedOperationException("Unsupported action: " + data.action()));
//            }
//        } catch (Exception e) {
//            log.error("[InventoryAction] Unexpected error handling action: {}", data.action(), e);
//            return Mono.error(e);
//        }
//    }
//
//    @Override
//    public GameMessageConvertor<PlayerInventoryActionModel, PlayerInventoryActionResultModel> getConvertor() {
//        return CONVERTOR;
//    }
//
//    // ---------- 内部转换器 ----------
//    private static class PlayerInventoryActionMessageConvertor
//            implements GameMessageConvertor<PlayerInventoryActionModel, PlayerInventoryActionResultModel> {
//
//        @Override
//        public PlayerInventoryActionModel convert(GameReq gameReq) {
//            CsPlayerInventoryAction csAction = gameReq.getCsPlayerInventoryAction();
//            PlayerInventoryAction action = convert(csAction.getAction());
//
//            return new PlayerInventoryActionModel(
//                    action,
//                    csAction.getItemId(),
//                    csAction.getAmount()
//            );
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            // 目前响应体无特殊字段，直接返回 builder
//            return builder;
//        }
//
//        private PlayerInventoryAction convert(icu.lyt0628.qs.proto.model.player.v1.PlayerInventoryAction protoAction) {
//            return switch (protoAction) {
//                case icu.lyt0628.qs.proto.model.player.v1.PlayerInventoryAction.PLAYER_INVENTORY_ACTION_USE_PROP -> PlayerInventoryAction.USE_PROP;
//                case icu.lyt0628.qs.proto.model.player.v1.PlayerInventoryAction.PLAYER_INVENTORY_ACTION_DROP_ITEM -> PlayerInventoryAction.DROP_ITEM;
//                default -> throw new IllegalArgumentException("Unsupported proto action: " + protoAction);
//            };
//        }
//    }
//}