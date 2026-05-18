//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.dto.InteractActionReqDto;
//import icu.lyt0628.qs.api.dto.InteractActionRespDto;
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.model.interact.Interaction;
//import icu.lyt0628.qs.model.interact.PickupInteraction;
//import icu.lyt0628.qs.model.item.ItemType;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//
///**
// * 客户端执行某次交互的动作确认
// */
//@Controller
//public class InteractActionRequestHandler implements RequestHandler<InteractActionReqDto, InteractActionRespDto> {
//    @Override
//    public Mono<InteractActionRespDto> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        InteractActionReqDto data = (InteractActionReqDto) domain;
//        // 查询到交互
//
//        // 交互记录需要持久化吗
//
//        Interaction interaction = null;
//        if(interaction instanceof PickupInteraction pickupInteraction){
//            ItemType itemType = pickupInteraction.getItemType();
//            String itemId = pickupInteraction.getItemId();
//            if(itemType == ItemType.WEAPON){
//                // 查询武器实例， 然后 clone 到玩家仓库
//            } else if (itemType == ItemType.PROP) {
//                // 增加玩家道具的计数
//            }
//        }
//        return null;
//    }
//
//    @Override
//    public GameMessageConvertor<InteractActionReqDto, InteractActionRespDto> getConvertor() {
//        return null;
//    }
//}
