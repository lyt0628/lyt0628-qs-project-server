package icu.lyt0628.qs.core.domain.story;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class PlayerEventState {
    /**
     * 事件id
     */
    private String eventId;
    /**
     * 当前故事点
     */
    private String current;
    /**
     * 故事线控制的实体
     */
    private List<String> controlEntities = new ArrayList<>();

    /**
     * 事件发展的历史故事点
     */
    private List<String> history = new ArrayList<>();
}