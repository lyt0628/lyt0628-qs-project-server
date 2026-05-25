package icu.lyt0628.qs.model.story;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.LinkedList;
import java.util.List;

/**
 * 事件，三层故事点结构的最底层，也是原子单元。由一系列故事点组成
 * 故事点组织成 DAG 结构
 * <p>
 * 事件是单入口的 DAG，完成条件是从入口可以遍历到结束
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Document
public class Event extends PersistStoryLayer {
    @Id
    private String id;

    /**
     * 起始故事点的 Id.
     */
    private String startPointId;
    /**
     * 是否是章节的结束事件。
     */
    private boolean isEnd;
    /**
     * 邻接事件
     */
    private List<String> adjacentIds = new LinkedList<>();

    @Transient
    private transient List<Event> adjacentEvents = new LinkedList<>();

    @Transient
    private transient List<StoryPoint> storyPoints = new LinkedList<>();
}
