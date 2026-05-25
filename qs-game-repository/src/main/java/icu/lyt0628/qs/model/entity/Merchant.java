package icu.lyt0628.qs.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.*;

/**
 * 商人配置， 所谓商人，就是一个对话中可能导出商人ui的交互npc。
 * 逻辑在对话选项处理器中
 */
@EqualsAndHashCode(callSuper = true)
@Document
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Merchant extends EntityComponent {

    /**
     * 商人的角色id， 只有顶级类别才有这个
     * 比如GenericCharacter，InteractableNpc。
     * 商人是InteractableNpc 下的子类别
     */
//    private String characterId;
    private List<GoodsItem> goods = new ArrayList<>();

    @Data
    private static class GoodsItem {
        private String itemClassId; // 客户端获取时要转换成完整的ItemStack
        private Map<Currency, Integer> prices = new HashMap<>();
        private int buyLimit = -1; // 无限次数购买
    }
}
