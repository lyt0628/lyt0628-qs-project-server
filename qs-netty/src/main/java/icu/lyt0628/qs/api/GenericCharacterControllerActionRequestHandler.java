//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.dto.*;
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.api.util.DtoUtils;
//import icu.lyt0628.qs.core.system.GenericCharacterSystemImpl;
//import icu.lyt0628.qs.core.system.PlayerCharacterControlSystem;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import icu.lyt0628.qs.proto.model.physics.v1.Vector2;
//import org.apache.commons.lang3.NotImplementedException;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//
///**
// * 由GenericCharacter 发起的行动请求，
// * 处理的是 GenericCharacterCharacter 特有的行动
// * 由 System 与影响服务器状态， 各个组件的信息自己往下同步，不由 System 管
// */
//@Controller
//public class GenericCharacterControllerActionRequestHandler
//    implements RequestHandler<GenericCharacterControllerActionReqDto, GenericCharacterViewActionRespDto> {
//    private final PlayerCharacterControlSystem playerCharacterControlSystem;
//    private final GenericCharacterSystemImpl genericCharacterActionSystemImplX;
//    public GenericCharacterControllerActionRequestHandler(PlayerCharacterControlSystem playerCharacterControlSystem, GenericCharacterSystemImpl genericCharacterActionSystemImplX) {
//
//        this.playerCharacterControlSystem = playerCharacterControlSystem;
//        this.genericCharacterActionSystemImplX = genericCharacterActionSystemImplX;
//    }
//
//    @Override
//    public Mono<GenericCharacterViewActionRespDto> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        var req = (GenericCharacterControllerActionReqDto) domain;
//        GenericCharacterControllerAction action = req.type();
//        // 执行服务
//        if(action == GenericCharacterControllerAction.SET_MOVE_DIRECTION){
//            GenericCharacterMoveCommandDto moveCommand = req.moveCommand();
//            return playerCharacterControlSystem.setMoveDirection(requestContext.getClient(), moveCommand.selfId(), moveCommand.moveDir(), moveCommand.run())
//                    // 移动请求不需要响应
//                    .then(Mono.empty());
//            // TODO： 如果无需返回消息就直接返回 empty 就能直接中断后面的所有流了
//
//            // Deprecated
//        } else if (action == GenericCharacterControllerAction.DODGE) {
//            // 翻滚动作
//            GenericCharacterMoveCommandDto moveCommand = req.moveCommand();
//            return playerCharacterControlSystem.dodge(requestContext.getClient(), moveCommand.selfId(), moveCommand.moveDir())
//                    // 移动请求不需要响应
//                    .then(Mono.empty());
//        } else if (action == GenericCharacterControllerAction.WEAPON_SKILL_A) {
//            GenericCharacterUseSkillCommandDto useWeaponSkillA = req.useWeaponSkillACommand();
//            return genericCharacterActionSystemImplX.useWeaponLightAttack(requestContext.getClient(),
//                    useWeaponSkillA.selfId(), useWeaponSkillA.targetIds(), useWeaponSkillA.stage())
//                    .then(Mono.just(new GenericCharacterViewActionRespDto()));
//        }
//        return Mono.just(new GenericCharacterViewActionRespDto());
//    }
//
//    private static final GenericCharacterActionMessageConvertor convertor = new GenericCharacterActionMessageConvertor();
//    @Override
//    public GameMessageConvertor<GenericCharacterControllerActionReqDto, GenericCharacterViewActionRespDto> getConvertor() {
//        return convertor;
//    }
//
//    private static class GenericCharacterActionMessageConvertor
//        implements GameMessageConvertor<GenericCharacterControllerActionReqDto, GenericCharacterViewActionRespDto>{
//
//        @Override
//        public GenericCharacterControllerActionReqDto convert(GameReq gameReq) {
//            var req = gameReq.getCsGenericCharacterViewAction();
//            var action = DtoUtils.convert(req.getAction());
//            String entityId = req.getEntityId();
//            switch (action) {
////                case WEAPON_SKILL_A -> {
////                    UseSkillCommand weaponSkillA = req.getUseWeaponSkillA();
////
////                    UseWeaponSkillStage stage = weaponSkillA.getUseWeaponSkillStage();
////                    String[] targetIds = new String[0];
////                    weaponSkillA.getTargetIdList().toArray(targetIds);
////                    var cmd = new GenericCharacterUseSkillCommandDto(selfId, targetIds, DtoUtils.convert(stage));
////                    return new GenericCharacterViewActionReqDto(action, null, cmd);
////                }
//                case SET_MOVE_DIRECTION -> {
//                    Vector2 moveDir = req.getMoveDirection();
//
//                    var cmd = new GenericCharacterMoveCommandDto(DtoUtils.convert(moveDir), true, entityId);
//                    return new GenericCharacterControllerActionReqDto(action, cmd, null);
//                }
//                case DODGE -> {
//                    Vector2 moveDir = req.getMoveDirection();
//
//                    var cmd = new GenericCharacterMoveCommandDto(DtoUtils.convert(moveDir), true, entityId);
//                    return new GenericCharacterControllerActionReqDto(action, cmd, null);
//                }
//                case null, default ->
//                    // TODO
//                {
//                    assert action != null;
//                    throw new NotImplementedException(action.toString());
//                }
//            }
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            return builder;
//        }
//    }
//}
//
