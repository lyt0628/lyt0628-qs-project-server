package icu.lyt0628.qs.common.ecs;

import reactor.core.publisher.Mono;

public interface Entity {
    String getID();
    <T> Mono<T> getComponentReactively(Class<T> clz);

    /**
     * 包含有这个类型的组件吗
     */
    <T> boolean containsComponent(Class<T> clz);
    /**
     * 同时提供非响应式接口，来提高灵活度，
     * 当然，复杂计算绝对不能提供非响应式接口
     */
    <T> T getComponent(Class<T> clz);
    void  addComponent(Component component);

    /**
     * 退出大世界的时候应该销毁所有大世界相关组件
     */
    void destroyComponent(Component component);
    void start();
    void destroy();

    void enable();
    void disable();

    boolean started();
    boolean enabled();
}
