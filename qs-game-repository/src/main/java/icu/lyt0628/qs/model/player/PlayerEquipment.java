package icu.lyt0628.qs.model.player;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

/**
 * 玩家的装备信息
 * 武器和道具
 */
@Document
@Data
@NoArgsConstructor
@ToString
@AllArgsConstructor
public class PlayerEquipment {
    @Id
    private String id;
    /**
     * 对于玩家玩家 1..1 的数据 直接用玩家id 作为记录id
     */
    private String playerId;
    /**
     * 左手武器槽
     */
    private List<String> leftWeapons = new ArrayList<>();
    /**
     * 右手武器槽
     */
    private List<String> rightWeapons = new ArrayList<>();
    /**
     * 道具槽
     */
    private List<String> props = new ArrayList<>();
}
