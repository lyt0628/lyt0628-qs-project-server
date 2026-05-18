package icu.lyt0628.qs.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Data
@Table
public class Level {
    /**
     * 记录的等级
     */
    @Id
    int level;
    /**
     * 升到下一等级所需的 经验
     */
    int exp;
}