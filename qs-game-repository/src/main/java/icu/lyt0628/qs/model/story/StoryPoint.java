package icu.lyt0628.qs.model.story;

import icu.lyt0628.qs.model.math.Transform;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 故事点，每个故事点代表一个表演，引导玩家做一件具体的事情。
 * 事件及以上的层级用于组织故事，只有故事点层级才是真正做事情的
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document
public abstract class StoryPoint extends StoryLayer {
    @Id
    private String id;

    /**
     * 故事点进入的时候对实体位置重新规范，常用于自由行动前，防止玩家位置.
     * 向玩家这类，游戏中特定的存在，其实体id 是预设好的.
     */
    private Map<String, Transform> initTransforms = new HashMap<>();
    /**
     * 故事点完成的时候对实体位置重新规范. 常用于过场表演故事点后.
     */
    private Map<String, Transform> finalTransforms = new HashMap<>();
    /**
     * 被表演控制的实体，期间要解除实体本身的控制逻辑
     */
    private List<String> controlEntities = new ArrayList<>();

    private List<String> adjacentIds = new ArrayList<>();

    @Transient
    private List<StoryPoint> adjacentStoryPoints = new ArrayList<>();

    public abstract StoryPointType getType();
}
