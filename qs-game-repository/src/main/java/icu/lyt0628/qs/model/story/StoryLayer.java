package icu.lyt0628.qs.model.story;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 故事层次基类
 */
@Data
public class StoryLayer {
    /**
     * 实体记录id，不是运行实体的 entityId
     * Spawn 表示一个确认，在当前故事结构中，一定要存在这个实体
     */
    private List<String> spawnEntities = new ArrayList<>();
    /**
     * Despawn 则表示在当前结构中一定不要存在这个实体
     * 用途是用来覆盖上层故事结构的Spawns。
     * 当一个 实体在不同层级有要求时候，由具体的层级决定
     */
    private List<String> despawnEntities = new ArrayList<>();

    // 故事点级别定义了完成条件，进入条件则要在各个故事层级都有配置，进入条件比较死板
    // MongoDB 是没办法自己引用自己的，所以我们 要么自定义转换器，要么直接先序列化成json再存进来

    // 储存外部数据
    private Object data;
}
