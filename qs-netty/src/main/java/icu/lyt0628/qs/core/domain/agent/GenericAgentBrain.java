package icu.lyt0628.qs.core.domain.agent;

public interface GenericAgentBrain {
    /**
     * 往黑板中添加一个行动
     */
    void addAction(GenericAgentAction action);

    /**
     * 清空黑板中的等待队列，用于提升后续加入行动的优先级
     */
    void clearActions();

    /**
     * 获取行动等待队列
     */
    GenericAgentAction[] getCandidates();

    /**
     * 在给定上下文下，决定当前循环执行的行动
     */
    GenericAgentAction decide(GenericAgentContext context);
}
