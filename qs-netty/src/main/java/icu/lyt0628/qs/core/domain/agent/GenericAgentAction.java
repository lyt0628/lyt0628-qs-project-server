package icu.lyt0628.qs.core.domain.agent;

public interface GenericAgentAction {
    /**
     * 获取行动的生命，在生命当中
     * 行动不会被打断
     */
    float getLifespan();

    /**
     * 执行一次本次行动
     */
    void update(GenericAgentContext context);
}
