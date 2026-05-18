//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.dto.InteractableNpcReqDto;
//import icu.lyt0628.qs.api.dto.InteractableNpcRespDto;
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.core.service.entity.InteractableNpcService;
//import icu.lyt0628.qs.model.interact.DialogInteraction;
//import icu.lyt0628.qs.model.interact.EventInteraction;
//import icu.lyt0628.qs.model.interact.InteractionType;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import icu.lyt0628.qs.proto.model.interact.v1.InteractType;
//import icu.lyt0628.qs.proto.model.interact.v1.InteractableNpc;
//import icu.lyt0628.qs.proto.model.interact.v1.Interaction;
//import icu.lyt0628.qs.proto.msg.v1.InteractableNpcResp;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//
//import java.util.List;
//
///**
// * 请求InteractableNpc 的配置数据
// */
//@Controller
//public class InteractableNpcRequestHandler
//    implements RequestHandler<InteractableNpcReqDto,
//        InteractableNpcRespDto> {
//    private final InteractableNpcService interactableNpcService;
//
//    public InteractableNpcRequestHandler(InteractableNpcService interactableNpcService) {
//        this.interactableNpcService = interactableNpcService;
//    }
//
//    @Override
//    public Mono<InteractableNpcRespDto> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        var req = (InteractableNpcReqDto)domain;
//
//        String entityRid = req.entityRid();
//
//        // TODO 查询故事进度，根据故事进度回传对应模型数据(MVC)
//        //  客户端查数据的使用应当根据实体的 rid. 即携带资源特征的实体id.
//        // entityRid 保证运行时的同一个实体，rid 在此之上确认这个实体的一个快照状态
//        return interactableNpcService.getByEntityRid(entityRid)
//                .map(InteractableNpcRespDto::new);
//    }
//
//    private static final InteractableNpcMessageConvertor convertor = new InteractableNpcMessageConvertor();
//    @Override
//    public GameMessageConvertor<InteractableNpcReqDto, InteractableNpcRespDto> getConvertor() {
//        return convertor;
//    }
//
//    private static class InteractableNpcMessageConvertor
//        implements GameMessageConvertor<InteractableNpcReqDto, InteractableNpcRespDto>
//    {
//
//        @Override
//        public InteractableNpcReqDto convert(GameReq gameReq) {
//            String entityId = gameReq.getReference();
//            return new InteractableNpcReqDto(entityId);
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder gameResp, Object domain) {
//            var resp = (InteractableNpcRespDto) domain;
//            List<Interaction> interactions = resp.interactableNpc().getInteractions().stream().map(interaction -> {
//                var builder = Interaction.newBuilder()
//                        .setId(interaction.getId())
//                        .setRepeat(interaction.isRepeat())
//                        .setType(convert(interaction.getType()))
//                        .setRepeatLimit(interaction.getRepeatLimit())
//                        .setPersist(interaction.isPersist());
//
//                if (interaction instanceof DialogInteraction dialogInteraction) {
//                    builder.setReference(dialogInteraction.getDialogId());
//                } else if (interaction instanceof EventInteraction eventInteraction) {
//                    builder.setReference(eventInteraction.getEventId());
//                }
//
//                return builder.build();
//            }).toList();
//            gameResp.setInteractableNpcResp(InteractableNpcResp.newBuilder()
//                            .setInteractableNpc(InteractableNpc.newBuilder()
//                                    .addAllInteractions(interactions)
//                                    .build())
//                    .build());
//            return gameResp;
//        }
//
//        private static InteractType convert(InteractionType type){
//            if(type == InteractionType.DIALOG){
//                return InteractType.INTERACT_TYPE_DIALOG;
//            }
//            else if(type == InteractionType.EVENT){
//                return InteractType.INTERACT_TYPE_EVENT;
//            }
//
//            return InteractType.INTERACT_TYPE_UNSPECIFIED;
//        }
//    }
//}
