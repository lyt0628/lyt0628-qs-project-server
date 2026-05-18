package icu.lyt0628.qs.model.player;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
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

    private String playerId;

    /**
     * 武器槽
     */
    private List<String> weapons = new ArrayList<>();
    /**
     * 道具槽
     */
    private List<String> props = new ArrayList<>();
}
