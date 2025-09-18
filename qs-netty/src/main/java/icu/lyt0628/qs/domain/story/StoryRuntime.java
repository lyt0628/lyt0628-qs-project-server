package icu.lyt0628.qs.domain.story;

import icu.lyt0628.qs.common.ecs.ComponentBase;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

/**
 * 维护 故事数据的运行时组件
 */
@Getter
@Setter
public class StoryRuntime extends ComponentBase {
    /**
     * 最近一个 故事信息更新时间的 unix 时间戳
     */
    private long updateTimestamp;
    /**
     * 客户端持有的事件状态
     */
    private Map<String, PlayerEventState> eventStateMap = new HashMap<>();
}
