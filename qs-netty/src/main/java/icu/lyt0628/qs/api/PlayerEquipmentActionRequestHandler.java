//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.dto.PlayerEquipmentActionDto;
//import icu.lyt0628.qs.api.dto.PlayerEquipmentActionReqDto;
//import icu.lyt0628.qs.api.dto.PlayerEquipmentRespDto;
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.core.service.player.PlayerCharacterEquipmentService;
//import icu.lyt0628.qs.core.service.player.PlayerEquipmentService;
//import icu.lyt0628.qs.model.item.ArmorSlot;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import icu.lyt0628.qs.proto.model.player.v1.PlayerEquipmentAction;
//import icu.lyt0628.qs.proto.msg.v1.CS_PlayerEquipmentAction;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.lang3.NotImplementedException;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//import top.kzre.neframework.core.Entity;
//
//@Slf4j
//@Controller
//public class PlayerEquipmentActionRequestHandler
//        implements RequestHandler<PlayerEquipmentActionReqDto, PlayerEquipmentRespDto> {
//
//    private final PlayerEquipmentService playerEquipmentService;
//    private final PlayerCharacterEquipmentService playerCharacterEquipmentService;
//
//    public PlayerEquipmentActionRequestHandler(PlayerEquipmentService playerEquipmentService,
//                                               PlayerCharacterEquipmentService playerCharacterEquipmentService) {
//        this.playerEquipmentService = playerEquipmentService;
//        this.playerCharacterEquipmentService = playerCharacterEquipmentService;
//    }
//
//    @Override
//    public Mono<PlayerEquipmentRespDto> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        PlayerEquipmentActionReqDto dto = (PlayerEquipmentActionReqDto) domain;
//        PlayerEquipmentActionDto action = dto.getAction();
//        Entity client = requestContext.getClient();
//
//        log.info("[PlayerEquipmentAction] Handling action: {}, slot: {}, itemId: {}, entityId: {}, client: {}",
//                action, dto.getSlot(), dto.getItemId(), dto.getEntityId(), client.getId());
//
//        try {
//            if (action == PlayerEquipmentActionDto.EQUIP_WEAPON) {
//                log.debug("[PlayerEquipmentAction] Equipping weapon to slot {} with itemId {}", dto.getSlot(), dto.getItemId());
//                return playerEquipmentService.equipWeapon(client, dto.getSlot(), dto.getItemId())
//                        .thenReturn(new PlayerEquipmentRespDto());
//            } else if (action == PlayerEquipmentActionDto.UNEQUIP_WEAPON) {
//                log.debug("[PlayerEquipmentAction] Unequipping weapon");
//                return playerEquipmentService.unequipWeapon(client)
//                        .thenReturn(new PlayerEquipmentRespDto());
//            } else if (action == PlayerEquipmentActionDto.SWITCH_WEAPON) {
//                log.debug("[PlayerEquipmentAction] Switching weapon");
//                return playerEquipmentService.switchWeapon(client)
//                        .thenReturn(new PlayerEquipmentRespDto());
//            } else if (action == PlayerEquipmentActionDto.SET_PROP_SLOT) {
//                log.debug("[PlayerEquipmentAction] Setting prop slot {} with itemId {}", dto.getSlot(), dto.getItemId());
//                return playerEquipmentService.setPropSlot(client, dto.getSlot(), dto.getItemId())
//                        .thenReturn(new PlayerEquipmentRespDto());
//            } else if (action == PlayerEquipmentActionDto.SET_WEAPON_SLOT) {
//                log.debug("[PlayerEquipmentAction] Setting weapon slot {} with itemId {}", dto.getSlot(), dto.getItemId());
//                return playerEquipmentService.setWeaponSlot(client, dto.getSlot(), dto.getItemId())
//                        .thenReturn(new PlayerEquipmentRespDto());
//            } else if (action == PlayerEquipmentActionDto.USE_PROP) {
//                log.debug("[PlayerEquipmentAction] Using prop in slot {}", dto.getSlot());
//                return playerEquipmentService.useProp(client, dto.getSlot())
//                        .thenReturn(new PlayerEquipmentRespDto());
//            } else if (action == PlayerEquipmentActionDto.SET_ARMOR_SLOT) {
//                log.debug("[PlayerEquipmentAction] Setting armor slot {} with armorId {}", dto.getSlot(), dto.getItemId());
//                // 将整型 slot 转换为 ArmorSlot 枚举（单个槽位）
//                ArmorSlot armorSlot = ArmorSlot.fromMask(dto.getSlot());
//                if (armorSlot == null) {
//                    return Mono.error(new IllegalArgumentException("Invalid armor slot mask: " + dto.getSlot()));
//                }
//                return playerCharacterEquipmentService.setArmorSlot(client, armorSlot, dto.getItemId())
//                        .thenReturn(new PlayerEquipmentRespDto());
//            }
//
//            log.warn("[PlayerEquipmentAction] Unsupported action: {}", action);
//            throw new NotImplementedException("Unsupported action: " + action);
//        } catch (Exception e) {
//            log.error("[PlayerEquipmentAction] Unexpected error handling action: {}", action, e);
//            return Mono.error(e);
//        }
//    }
//
//    private static final PlayerEquipmentActionMessageConvertor convertor = new PlayerEquipmentActionMessageConvertor();
//
//    @Override
//    public GameMessageConvertor<PlayerEquipmentActionReqDto, PlayerEquipmentRespDto> getConvertor() {
//        return convertor;
//    }
//
//    @Slf4j
//    private static class PlayerEquipmentActionMessageConvertor
//            implements GameMessageConvertor<PlayerEquipmentActionReqDto, PlayerEquipmentRespDto> {
//
//        @Override
//        public PlayerEquipmentActionReqDto convert(GameReq gameReq) {
//            log.debug("[PlayerEquipmentAction] Converting request: {}", gameReq.getHeader().getPath());
//            CS_PlayerEquipmentAction csAction = gameReq.getCsPlayerEquipmentAction();
//            PlayerEquipmentActionDto action = convertAction(csAction.getAction());
//
//            PlayerEquipmentActionReqDto dto = new PlayerEquipmentActionReqDto();
//            dto.setAction(action);
//            dto.setEntityId(csAction.getEntityId());
//            dto.setItemId(csAction.getItemId());
//            dto.setSlot(csAction.getSlot());
//
//            log.debug("[PlayerEquipmentAction] Converted to DTO: action={}, slot={}, itemId={}, entityId={}",
//                    action, dto.getSlot(), dto.getItemId(), dto.getEntityId());
//            return dto;
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            log.debug("[PlayerEquipmentAction] Converting response for domain: {}", domain);
//            // 响应暂时无需填充
//            return builder;
//        }
//
//        private static PlayerEquipmentActionDto convertAction(PlayerEquipmentAction action) {
//            log.trace("[PlayerEquipmentAction] Converting proto action: {}", action);
//            return switch (action) {
//
//                case PLAYER_EQUIPMENT_ACTION_EQUIP_WEAPON -> PlayerEquipmentActionDto.EQUIP_WEAPON;
//                case PLAYER_EQUIPMENT_ACTION_USE_PROP -> PlayerEquipmentActionDto.USE_PROP;
//                case PLAYER_EQUIPMENT_ACTION_SET_PROP_SLOT -> PlayerEquipmentActionDto.SET_PROP_SLOT;
//                case PLAYER_EQUIPMENT_ACTION_SET_WEAPON_SLOT -> PlayerEquipmentActionDto.SET_WEAPON_SLOT;
//                case PLAYER_EQUIPMENT_ACTION_UNEQUIP_WEAPON -> PlayerEquipmentActionDto.UNEQUIP_WEAPON;
//                case PLAYER_EQUIPMENT_ACTION_SWITCH_WEAPON -> PlayerEquipmentActionDto.SWITCH_WEAPON;
//                case PLAYER_EQUIPMENT_ACTION_SET_ARMOR_SLOT -> PlayerEquipmentActionDto.SET_ARMOR_SLOT;   // 新增
//                case null, default -> {
//                    log.error("[PlayerEquipmentAction] Unknown proto action: {}", action);
//                    throw new NotImplementedException("Unknown action: " + action);
//                }
//            };
//        }
//    }
//}