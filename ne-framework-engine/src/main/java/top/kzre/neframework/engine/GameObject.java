package top.kzre.neframework.engine;


import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public interface GameObject {
    /**
     * 返回该 GameObject 的唯一实例标识（ID）。
     */
    String getId();

    String getName();

    GameWorld getWorld();

    List<ObjectBehaviour> getComponents();

    <T> boolean containsComponent(Class<T> clz);


    <T> List<T> getComponents(Class<T> clz);

    <T> T getOrAddComponent(Class<T> clz, Supplier<T> creator);

    <T> T requireComponent(Class<T> clz);

    <T> Optional<T> findComponent(Class<T> clz);

    void addComponent(ObjectBehaviour objectBehaviour);

    void start();

    void destroy();

    /**
     * 销毁一个组件
     */
    void destroy(ObjectBehaviour behaviour);

    void enable();

    void disable();

    boolean started();

    boolean enabled();

    Transform getTransform();

    boolean isDestroyed();
}
