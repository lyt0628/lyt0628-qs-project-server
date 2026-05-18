package icu.lyt0628.qs.model.player;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 玩家仓库
 * 武器是指向记录实例
 * 道具是记录道具class和对应数量
 * 先使用 mongo 后面转成postgresql
 */
@Document
@Data
@NoArgsConstructor
@ToString
@EqualsAndHashCode
@AllArgsConstructor
public class PlayerInventory {
    /**
     * 仓库所属的玩家id
     */
    @Id
    private String playerId;

    /**
     * 持有的武器实例id,数据一样，仓库会折叠显示，但数据库还是得一个一个分开才行
     */
    private List<String> weapons = new ArrayList<>();
    private List<String> armors = new ArrayList<>();

    /**
     * 持有的道具及其数量
     */
    private Map<String, Integer> props = new HashMap<>();
    private Map<String, Integer> equipmentMaterials = new HashMap<>();
    private Map<String, Integer> characterMaterials = new HashMap<>();
}
