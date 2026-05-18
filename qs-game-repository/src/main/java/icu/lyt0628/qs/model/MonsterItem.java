package icu.lyt0628.qs.model;

import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 击败怪物后的掉落物
 */
@Data
@Document
public class MonsterItem {
    private String entityId;
    private String entityRid;

    // 物品
}