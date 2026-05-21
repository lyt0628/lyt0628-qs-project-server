package icu.lyt0628.qs.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InteractActionReqDto {
    /**
     * 交互 Npc 的id，是interaction 的聚合根
     */
    private String interactableNpc;
    /**
     * 交互id， 是交互npc 聚合根内的实体
     */
    private String interactionId;
}
