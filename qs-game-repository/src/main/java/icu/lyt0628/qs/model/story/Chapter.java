package icu.lyt0628.qs.model.story;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

/**
 * 章节，三层故事结构的第二层，由一系列事件组成。
 * 章节还是没有简单DAG
 *
 * 章节是一个比较合适的故事设计关注点，主线任务的一环，一个支线任务。
 * 事件的组织是简单 DAG， 是按路径遍历的情况。
 *
 * 依赖型的故事组织，使用 Guard 表示，而不是构建图来表示，这样子更好维护。也更灵活
 *
 * 章节完成的条件是沿着所有根出发，都能所有到结束，而不是在中途
 * 被 Guard 或者是遇到正在进行的节点
 * TODO 修改章节，使其维持简单的单个 DAG， 把幕层级改成 Chapter 的 DAG
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document
public class Chapter extends PersistStoryLayer{
    @Id
    private String id;

    private String rootEventId;

    private List<String> adjacentIds = new ArrayList<>();

    @Transient
    private transient List<Chapter> adjacentChapters = new ArrayList<>();

    /**
     * 平铺的，属于该章节的所有事件
     */
    @Transient
    private transient List<Event> events = new ArrayList<>();

}