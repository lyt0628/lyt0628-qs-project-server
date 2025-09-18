package icu.lyt0628.qs.model.combat;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 技能中的数据都要抽出来放数据库
 */
@Document
public class CombatEffect {
    @Id
    private String id;
}
