package icu.lyt0628.qs.core.domain.story;

import icu.lyt0628.qs.core.ComponentBase;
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
     * 客户端持有的事件状态
     */
    private Map<String, PlayerEventState> eventStateMap = new HashMap<>();
}
