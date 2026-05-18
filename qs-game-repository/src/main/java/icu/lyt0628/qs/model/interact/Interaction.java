package icu.lyt0628.qs.model.interact;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 交互形式基类，用于 把几个子类型聚合在MongoDB 文档中
 */
@Data

public abstract class Interaction {
    /**
     * 交互本身需要追踪实体
     */
    @Id
    private String id;

    /**
     * 交互是否可以重复，
     */
    private boolean repeat;
    /**
     * 重复的次数上下，
     * repeat 为 true， limit 为 0， 表示无限重复
     * 无限重复的节点必须作为责任链的结尾
     * int 默认为0， 所以默认就是无限重复
     */
    private int repeatLimit;

    /**
     * 是否持久化交互，如果持久化交互
     * 那么如果一个对话次数优先，累积用外
     * 反之，每次登录都会重新触发
     *
     * 由其他系统控制进度的应该设置为False，像是 Story 关注的对话
     */
    private boolean persist;

    public abstract InteractionType getType();

    public boolean IsDeadRepeat(){
        return repeat && repeatLimit == 0;
    }
}
