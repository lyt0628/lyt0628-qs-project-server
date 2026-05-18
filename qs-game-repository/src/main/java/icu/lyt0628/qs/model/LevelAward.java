package icu.lyt0628.qs.model;

import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 等级奖励，升到该等级获得的奖励
 */
@Data
@Document
public class LevelAward {
    private int level;

}