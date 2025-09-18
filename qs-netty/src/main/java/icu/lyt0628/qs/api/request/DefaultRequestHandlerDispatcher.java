package icu.lyt0628.qs.api.request;


import icu.lyt0628.qs.api.*;
import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.constant.MessagePaths;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import icu.lyt0628.qs.proto.RespType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Slf4j
@Component
public class DefaultRequestHandlerDispatcher
    implements RequestHandlerDispatcher {
    ConcurrentMap<String, RequestHandler<?, ?>> handlerMap = new ConcurrentHashMap<>();

    private DefaultRequestHandlerDispatcher(
            GameStoryRequestHandler gameStoryRequestHandler,
            ActRequestHandler actRequestHandler,
            ChapterRequestHandler chapterRequestHandler,
            EventRequestHandler eventRequestHandler,
            PlayerStoryContextRequestHandler playerStoryContextRequestHandler,
            StoryActionRequestHandler storyActionRequestHandler,
            PerformanceRequestHandler performanceRequestHandler,
            DialogRequestHandler dialogRequestHandler,
            PlayerStoryProgressRequestHandler playerStoryProgressRequestHandler,
            GenericCharacterControllerActionRequestHandler genericCharacterControllerActionRequestHandler,
            InteractableNpcRequestHandler interactableNpcRequestHandler,
            GenericCharacterRequestHandler genericCharacterRequestHandler,
            LoginRequestHandler loginRequestHandler,
            ExitWorldRequestHandler exitWorldRequestHandler,
            QuitGameRequestHandler quitGameRequestHandler,
            WeaponInstanceRequestHandler weaponInstanceRequestHandler,
            WeaponRequestHandler weaponRequestHandler,
            PlayerEquipmentActionRequestHandler playerEquipmentActionRequestHandler,
            GenericCharacterActionRequestHandler genericCharacterActionRequestHandler,
            PickupItemRequestController pickupItemRequestController) {
        addHandler(MessagePaths.CS_GAME_STORY, gameStoryRequestHandler);
        addHandler(MessagePaths.CS_ACT, actRequestHandler);
        addHandler(MessagePaths.CS_CHAPTER, chapterRequestHandler);;
        addHandler(MessagePaths.CS_EVENT, eventRequestHandler);
        addHandler(MessagePaths.CS_STORY_ACTION, storyActionRequestHandler);
        addHandler(MessagePaths.CS_PLAYER_STORY_CONTEXT, playerStoryContextRequestHandler);
        addHandler(MessagePaths.CS_PERFORMANCE, performanceRequestHandler);
        addHandler(MessagePaths.CS_PICKUP_ITEM, pickupItemRequestController);
        addHandler("msg.dialog", dialogRequestHandler);
        addHandler(MessagePaths.MESSAGE_PLAYER_STORY_PROGRESS, playerStoryProgressRequestHandler);
        addHandler(MessagePaths.CS_GENERIC_CHARACTER_VIEW_ACTION, genericCharacterControllerActionRequestHandler);
        addHandler(MessagePaths.MESSAGE_INTERACTABLE_NPC, interactableNpcRequestHandler);
        addHandler(MessagePaths.MESSAGE_GENERIC_CHARACTER, genericCharacterRequestHandler);
        addHandler(MessagePaths.MESSAGE_LOGIN, loginRequestHandler);
        addHandler(MessagePaths.MESSAGE_EXIT_WORLD, exitWorldRequestHandler);
        addHandler(MessagePaths.MESSAGE_QUIT_GAME, quitGameRequestHandler);
        addHandler(MessagePaths.CS_WEAPON, weaponRequestHandler);
        addHandler(MessagePaths.CS_WEAPON_INSTANCE, weaponInstanceRequestHandler);
        addHandler(MessagePaths.CS_PLAYER_EQUIPMENT_ACTION, playerEquipmentActionRequestHandler);
        addHandler(MessagePaths.CS_GENERIC_CHARACTER_ACTION, genericCharacterActionRequestHandler);
    }


    public void addHandler(String path, RequestHandler<?, ?> handler) {
        handlerMap.putIfAbsent(path,handler);
    }


    public Mono<GameResp> dispatch(GameReq gameReq, Entity client){
        var header = gameReq.getHeader();
        var path = header.getPath();
        String tag = header.getTag();

        DefaultRequestContext requestContext = new DefaultRequestContext(client);
        DefaultResponseContext responseContext = new DefaultResponseContext();
        GameResp.Builder respBuilder = GameResp.newBuilder();

        var handler = handlerMap.get(path);
        if(handler == null){
            log.error("No such RequestHandler for {}", path);
        }
        assert handler != null;
        var convertor = handler.getConvertor();

        return  Mono.just(gameReq)
                .map(convertor::convert)
                .flatMap(domain->handler.handle(domain, requestContext, responseContext))
                .map(domain->convertor.convert(respBuilder, domain))
                .map(r-> r.setHeader(GameResp.RespHeader.newBuilder()
                                .setType(RespType.RESP_TYPE_RESP)
                                .setTimestamp(Instant.now().toEpochMilli())
                                .setPath(path)

                                .setTag(tag)
//                                .setEndOfStream(false)
                        .build()).build());
    }
}