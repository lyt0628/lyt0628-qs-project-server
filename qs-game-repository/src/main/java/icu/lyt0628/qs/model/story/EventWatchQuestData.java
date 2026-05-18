package icu.lyt0628.qs.model.story;

import lombok.Data;

@Data
public class EventWatchQuestData {
    /**
     * 任务ID
     */
    private String questId;
    /**
     * 该节点是任务的开始，进入该节点时候，任务开始
     */
    private boolean start;
    /**
     * 该节点是任务的结束，该节点结束时候，任务完成
     */
    private boolean end;

    // TODO 任务开始，但是还没有解锁
    // 解锁条件需要设置两份
    // 任务的条件设置
    // 故事节点的条件设置，务必保证两者一样，或者任务来读取故事节点的条件
}
