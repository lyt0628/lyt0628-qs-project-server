//package icu.lyt0628.qs.api.request;
//
//
//import icu.lyt0628.qs.api.*;
//import icu.lyt0628.qs.constant.MessagePaths;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import icu.lyt0628.qs.proto.RespType;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Component;
//import reactor.core.publisher.Mono;
//import top.kzre.neframework.core.Entity;
//
//import java.time.Instant;
//import java.util.concurrent.ConcurrentHashMap;
//import java.util.concurrent.ConcurrentMap;
//
//@Slf4j
//@Component
//public class DefaultRequestHandlerDispatcher
//    implements RequestHandlerDispatcher {
//    ConcurrentMap<String, RequestHandler<?, ?>> handlerMap = new ConcurrentHashMap<>();
//
//    private DefaultRequestHandlerDispatcher(
//            GameStoryRequestHandler gameStoryRequestHandler,
//            PlayerQuestActionRequestHandler playerQuestActionRequestHandler,
//            ActRequestHandler actRequestHandler,
//            ChapterRequestHandler chapterRequestHandler,
//            EventRequestHandler eventRequestHandler,
//            PlayerStoryContextRequestHandler playerStoryContextRequestHandler,
//            StoryActionRequestHandler storyActionRequestHandler,
//            PerformanceRequestHandler performanceRequestHandler,
//            ArmorInstanceRequestHandler armorInstanceRequestHandler,
////            DialogRequestHandler dialogRequestHandler,
//            LevelCombatDataRequestHandler levelCombatDataRequestHandler,
//            PlayerStoryProgressRequestHandler playerStoryProgressRequestHandler,
//            GenericCharacterControllerActionRequestHandler genericCharacterControllerActionRequestHandler,
//            InteractableNpcRequestHandler interactableNpcRequestHandler,
//            GenericCharacterRequestHandler genericCharacterRequestHandler,
//            OldLoginRequestHandler oldLoginRequestHandler,
//            ExitWorldRequestHandler exitWorldRequestHandler,
//            QuitGameRequestHandler quitGameRequestHandler,
//            WeaponInstanceRequestHandler weaponInstanceRequestHandler,
//            WeaponRequestHandler weaponRequestHandler,
//            PlayerCharacterRequestHandler playerCharacterRequestHandler,
//            PlayerEquipmentActionRequestHandler playerEquipmentActionRequestHandler,
//            OldPlayerInventoryActionRequestHandler playerInventoryActionRequestHandler,
//            GenericCharacterActionRequestHandler genericCharacterActionRequestHandler,
//            QuestListRequestHandler questListRequestHandler,
//            PlayerQuestStateListRequestHandler playerQuestStateListRequestHandler,
////            PickupItemRequestHandler pickupItemRequestHandler,
//            TestRequestHandler testRequestHandler,
//            PickableItemRequestHandler pickableItemRequestHandler,
//            OldPlayerInventoryRequestHandler oldPlayerInventoryRequestHandler,
//            AgentCharacterRequestHandler agentCharacterRequestHandler,
//            QuestRequestHandler questRequestHandler,
//            PropRequestHandler propRequestHandler,
//            ResetWorldRequestHandler resetWorldRequestHandler) {
//        addHandler(MessagePaths.CS_GAME_STORY, gameStoryRequestHandler);
//        addHandler(MessagePaths.CS_ACT, actRequestHandler);
//        addHandler(MessagePaths.CS_CHAPTER, chapterRequestHandler);;
//        addHandler(MessagePaths.CS_EVENT, eventRequestHandler);
//        addHandler(MessagePaths.CS_STORY_ACTION, storyActionRequestHandler);
//        addHandler(MessagePaths.CS_PLAYER_STORY_CONTEXT, playerStoryContextRequestHandler);
//        addHandler(MessagePaths.CS_PERFORMANCE, performanceRequestHandler);
//        addHandler(MessagePaths.CS_PICKUP_ITEM, pickupItemRequestHandler);
//        addHandler(MessagePaths.CS_LEVEL_COMBAT_DATA, levelCombatDataRequestHandler);
////        addHandler("msg.dialog", dialogRequestHandler);
//        addHandler(MessagePaths.TEST, testRequestHandler);
//        addHandler(MessagePaths.MESSAGE_PLAYER_STORY_PROGRESS, playerStoryProgressRequestHandler);
//        addHandler(MessagePaths.CS_GENERIC_CHARACTER_VIEW_ACTION, genericCharacterControllerActionRequestHandler);
//        addHandler(MessagePaths.MESSAGE_INTERACTABLE_NPC, interactableNpcRequestHandler);
//        addHandler(MessagePaths.MESSAGE_GENERIC_CHARACTER, genericCharacterRequestHandler);
//        addHandler(MessagePaths.MESSAGE_LOGIN, oldLoginRequestHandler);
//        addHandler(MessagePaths.MESSAGE_EXIT_WORLD, exitWorldRequestHandler);
//        addHandler(MessagePaths.MESSAGE_QUIT_GAME, quitGameRequestHandler);
//        addHandler(MessagePaths.CS_WEAPON, weaponRequestHandler);
//        addHandler(MessagePaths.CS_WEAPON_INSTANCE, weaponInstanceRequestHandler);
//        addHandler(MessagePaths.CS_PLAYER_EQUIPMENT_ACTION, playerEquipmentActionRequestHandler);
//        addHandler(MessagePaths.CS_GENERIC_CHARACTER_ACTION, genericCharacterActionRequestHandler);
//        addHandler(MessagePaths.CS_PLAYER_INVENTORY, oldPlayerInventoryRequestHandler);
//        addHandler(MessagePaths.CS_PROP, propRequestHandler);
//        addHandler(MessagePaths.CS_PICKABLE_ITEM, pickableItemRequestHandler);
//        addHandler(MessagePaths.CS_RESET_WORLD, resetWorldRequestHandler);
//        addHandler(MessagePaths.CS_QUEST_LIST, questListRequestHandler);
//        addHandler(MessagePaths.CS_PLAYER_QUEST_STATE_LIST, playerQuestStateListRequestHandler);
//        addHandler(MessagePaths.CS_PLAYER_INVENTORY_ACTION, playerInventoryActionRequestHandler);
//        addHandler(MessagePaths.CS_QUEST, questRequestHandler);
//        addHandler(MessagePaths.CS_PLAYER_CHARACTER, playerCharacterRequestHandler);
//        addHandler(MessagePaths.CS_AGENT_CHARACTER, agentCharacterRequestHandler);
//        addHandler(MessagePaths.CS_ARMOR_INSTANCE, armorInstanceRequestHandler);
//        addHandler(MessagePaths.CS_PLAYER_QUEST_ACTION, playerQuestActionRequestHandler);
//    }
//
//
//    public void addHandler(String path, RequestHandler<?, ?> handler) {
//        handlerMap.putIfAbsent(path,handler);
//    }
//
//
//    public Mono<GameResp> dispatch(GameReq gameReq, Entity client) {
//        var header = gameReq.getHeader();
//        var path = header.getPath();
//        String tag = header.getTag();
//
//        DefaultRequestContext requestContext = new DefaultRequestContext(client);
//        DefaultResponseContext responseContext = new DefaultResponseContext();
//        GameResp.Builder respBuilder = GameResp.newBuilder();
//
//        var handler = handlerMap.get(path);
//        if (handler == null) {
//            String errorMsg = String.format("No RequestHandler registered for path: '%s'", path);
//            log.error(errorMsg);
//            return Mono.error(new IllegalArgumentException(errorMsg));
//        }
//
//        var convertor = handler.getConvertor();
//        if (convertor == null) {
//            String errorMsg = String.format("RequestHandler for path '%s' has null convertor", path);
//            log.error(errorMsg);
//            return Mono.error(new IllegalStateException(errorMsg));
//        }
//
//        return Mono.just(gameReq)
//                .map(req -> {
//                    try {
//                        Object domain = convertor.convert(req);
//                        if (domain == null) {
//                            throw new IllegalStateException(
//                                    String.format("Convertor returned null for request on path '%s'", path));
//                        }
//                        return domain;
//                    } catch (Exception e) {
//                        log.error("Failed to convert request on path '{}': {}", path, e.getMessage(), e);
//                        throw new RuntimeException("Request conversion failed: " + e.getMessage(), e);
//                    }
//                })
//                .flatMap(domain -> {
//                    try {
//                        return handler.handle(domain, requestContext, responseContext);
//                    } catch (Exception e) {
//                        log.error("Handler execution failed for path '{}': {}", path, e.getMessage(), e);
//                        return Mono.error(new RuntimeException("Handler execution failed: " + e.getMessage(), e));
//                    }
//                })
//                .map(domain -> {
//                    try {
//                        GameResp.Builder result = convertor.convert(respBuilder, domain);
//                        if (result == null) {
//                            throw new IllegalStateException(
//                                    String.format("Convertor returned null GameResp for domain on path '%s'", path));
//                        }
//                        return result;
//                    } catch (Exception e) {
//                        log.error("Failed to convert response on path '{}': {}", path, e.getMessage(), e);
//                        throw new RuntimeException("Response conversion failed: " + e.getMessage(), e);
//                    }
//                })
//                .map(r -> r.setHeader(GameResp.RespHeader.newBuilder()
//                        .setType(RespType.RESP_TYPE_RESP)
//                        .setTimestamp(Instant.now().toEpochMilli())
//                        .setPath(path)
//                        .setTag(tag)
//                        .build()).build())
//                .onErrorResume(e -> {
//                    // 统一错误响应构建（可选）
//                    log.error("Request processing failed for path '{}': {}", path, e.getMessage(), e);
//                    GameResp errorResp = GameResp.newBuilder()
//                            .setHeader(GameResp.RespHeader.newBuilder()
//                                    .setType(RespType.RESP_TYPE_RESP) // TODO 设置错误码
//                                    .setTimestamp(Instant.now().toEpochMilli())
//                                    .setPath(path)
//                                    .setTag(tag)
//                                    .build())
//                            .build();
//                    return Mono.just(errorResp);
//                });
//    }
//}