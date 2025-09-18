package icu.lyt0628.qs.api.dto;

import lombok.Data;

@Data
public class PlayerEquipmentActionReqDto {
    private PlayerEquipmentActionDto action;
    private String itemId;
    private int slot;
    private String entityId;
}
