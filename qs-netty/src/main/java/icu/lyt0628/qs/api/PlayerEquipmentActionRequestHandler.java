package icu.lyt0628.qs.api;

import icu.lyt0628.qs.api.dto.PlayerEquipmentActionDto;
import icu.lyt0628.qs.api.dto.PlayerEquipmentActionReqDto;
import icu.lyt0628.qs.api.dto.PlayerEquipmentRespDto;
import icu.lyt0628.qs.api.request.GameMessageConvertor;
import icu.lyt0628.qs.api.request.RequestContext;
import icu.lyt0628.qs.api.request.RequestHandler;
import icu.lyt0628.qs.api.request.ResponseContext;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import icu.lyt0628.qs.proto.model.player.v1.PlayerEquipmentAction;
import icu.lyt0628.qs.proto.msg.v1.CS_PlayerEquipmentAction;
import icu.lyt0628.qs.system.PlayerEquipmentSystem;
import org.apache.commons.lang3.NotImplementedException;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Mono;

/**
 * 1. 设置槽位
 * 2. 装备或者卸装武器
 * 3. 使用道具
 */
@Controller
public class PlayerEquipmentActionRequestHandler
    implements RequestHandler<PlayerEquipmentActionReqDto, PlayerEquipmentRespDto> {
    private final PlayerEquipmentSystem playerEquipmentSystem;

    public PlayerEquipmentActionRequestHandler(PlayerEquipmentSystem playerEquipmentSystem) {
        this.playerEquipmentSystem = playerEquipmentSystem;
    }

    @Override
    public Mono<PlayerEquipmentRespDto> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
        PlayerEquipmentActionReqDto dto = (PlayerEquipmentActionReqDto) domain;
        PlayerEquipmentActionDto action = dto.getAction();
        // entityRid 从 数据组件获取
        if(action == PlayerEquipmentActionDto.EQUIP_RIGHT_WEAPON){
            return playerEquipmentSystem.equipRightWeapon(requestContext.getClient(), dto.getSlot(), dto.getItemId())
                    // 无需响应
                    .then(Mono.empty());
        }
        else if(action == PlayerEquipmentActionDto.UNEQUIP_RIGHT_WEAPON){
            return playerEquipmentSystem.unequipRightWeapon(requestContext.getClient())
                    // 无需响应
                    .then(Mono.empty());
        }
        throw new NotImplementedException();
    }
    private static final PlayerEquipmentActionMessageConvertor convertor = new PlayerEquipmentActionMessageConvertor();

    @Override
    public GameMessageConvertor<PlayerEquipmentActionReqDto, PlayerEquipmentRespDto> getConvertor() {
        return convertor;
    }

    private static class  PlayerEquipmentActionMessageConvertor implements  GameMessageConvertor<PlayerEquipmentActionReqDto, PlayerEquipmentRespDto>
    {

        @Override
        public PlayerEquipmentActionReqDto convert(GameReq gameReq) {
            CS_PlayerEquipmentAction csPlayerEquipmentAction = gameReq.getCsPlayerEquipmentAction();
            PlayerEquipmentActionDto action = convert(csPlayerEquipmentAction.getAction());

            PlayerEquipmentActionReqDto dto = new PlayerEquipmentActionReqDto();
            dto.setAction(action);
            dto.setEntityId(csPlayerEquipmentAction.getEntityId());
            dto.setItemId(csPlayerEquipmentAction.getItemId());
            dto.setSlot(csPlayerEquipmentAction.getSlot());
            return dto;
        }

        @Override
        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
            return builder;
        }


        private static PlayerEquipmentActionDto convert(PlayerEquipmentAction action){
            return switch (action) {
                case PLAYER_EQUIPMENT_ACTION_EQUIP_LEFT -> PlayerEquipmentActionDto.EQUIP_LEFt_WEAPON;
                case PLAYER_EQUIPMENT_ACTION_EQUIP_RIGHT -> PlayerEquipmentActionDto.EQUIP_RIGHT_WEAPON;
                case PLAYER_EQUIPMENT_ACTION_USE_PROP -> PlayerEquipmentActionDto.USE_PROP;
                case PLAYER_EQUIPMENT_ACTION_SET_LEFT_WEAPON -> PlayerEquipmentActionDto.SET_LEFT_WEAPON;
                case PLAYER_EQUIPMENT_ACTION_SET_PROP -> PlayerEquipmentActionDto.SET_PROP;
                case PLAYER_EQUIPMENT_ACTION_SET_RIGHT_WEAPON -> PlayerEquipmentActionDto.SET_RIGHT_WEAPON;
                case PLAYER_EQUIPMENT_ACTION_UNEQUIP_RIGHT_WEAPON -> PlayerEquipmentActionDto.UNEQUIP_RIGHT_WEAPON;
                case null, default -> {
                    throw new NotImplementedException();
                }
            };
        }

    }
}
