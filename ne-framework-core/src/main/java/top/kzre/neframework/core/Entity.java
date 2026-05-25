package top.kzre.neframework.core;

import reactor.core.publisher.Mono;

import java.util.Optional;
import java.util.function.Supplier;

public interface Entity {
    String getId();

    @Deprecated
    <T> Mono<T> getComponentReactively(Class<T> clz);

    /**
     * 包含有这个类型的组件吗
     */
    <T> boolean containsComponent(Class<T> clz);

    /**
     * 同时提供非响应式接口，来提高灵活度，
     * 当然，复杂计算绝对不能提供非响应式接口
     */

    <T> T requireComponent(Class<T> clz);

    <T> Optional<T> findComponent(Class<T> clz);

    void addComponent(Component component);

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

    default <T> ContextEvent<T> eventOf(T event) {
        return new DefaultContextEvent<>(event, this);
    }

    /**
     * 获取或创建指定类型的组件，并确保组件处于激活状态。
     *
     * @param componentClass 组件类型
     * @param creator        当组件不存在时，用于创建新实例的供应器
     * @param <T>            组件类型
     * @return 已存在或新创建的组件（已激活）
     */
    default <T extends Component> T getOrAddComponent(Class<T> componentClass, Supplier<T> creator) {
        if (this.containsComponent(componentClass)) {
            return this.requireComponent(componentClass);
        } else {
            T component = creator.get();
            this.addComponent(component);
            return component;
        }
    }


}
