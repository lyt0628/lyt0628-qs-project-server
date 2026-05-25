//package top.kzre.neframework.common.util;
//
//
//
//import lombok.Getter;
//import lombok.NonNull;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.lang3.StringUtils;
//
//
//import java.util.Objects;
//import java.util.Optional;
//import java.util.concurrent.ConcurrentLinkedDeque;
//import java.util.concurrent.atomic.AtomicBoolean;
//import java.util.function.Supplier;
//
//
/// **
// * 组件模式支持
// */
//@Slf4j
//public class Entity {
//    @Getter
//    private final String id;
//    private final ConcurrentLinkedDeque<Component> components = new ConcurrentLinkedDeque<>();
//    private final AtomicBoolean started = new AtomicBoolean(false);
//    private final AtomicBoolean enabled = new AtomicBoolean(false);
//
//    public Entity(String id) {
//        if (StringUtils.isBlank(id)) {
//            throw new IllegalArgumentException("id");
//        }
//        this.id = id;
//    }
//
//    public <T> boolean containsComponent(@NonNull Class<T> clz) {
//
//        return findComponent(clz).isPresent();
//    }
//
//
//    public <T> T requireComponent(@NonNull Class<T> clz) {
//        Objects.requireNonNull(clz, "clz cannot be null.");
//
//        Optional<T> optional = findComponent(clz);
//        return optional.orElseThrow(()->new IllegalStateException("No such component:" + clz.getName()));
//    }
//
//
//    public <T> Optional<T> findComponent(@NonNull Class<T> clz) {
//        return components.stream()
//                .filter(comp -> clz.isAssignableFrom(comp.getClass()))
//                .findFirst()
//                .map(clz::cast);
//    }
//
//
//
//    public void addComponent(@NonNull Component component) {
//
//        components.add(component);
//        component.setEntity(this);
//
//        // 自动触发生命周期方法
//        triggerLifecycleMethods(component);
//    }
//
//
//    public void destroyComponent(@NonNull Component component) {
//        assert component.getEntity() == this;
//        component.onDestroy();
//        this.components.remove(component);
//    }
//
//    private void triggerLifecycleMethods(Component comp) {
//        if (started.get()) {
//            comp.onStart();
//            if (enabled.get()) {
//                comp.onEnable();
//            }
//        }
//    }
//
//
//    public void start() {
//        if (started.compareAndSet(false, true)) {
//            components.forEach(Component::onStart);
//            enable();
//        } else {
//            log.warn("Entry {} already started", id);
//        }
//    }
//
//
//    public void enable() {
//        if (!started.get()) {
//            log.error("Cannot enable Entry {} - not started yet", id);
//            return;
//        }
//
//        if (enabled.compareAndSet(false, true)) {
//            components
//                    .stream().filter(Component::isActive) // 只启动激活的组件
//                    .forEach(Component::onEnable);
//        } else {
//            log.warn("Entry {} already enabled", id);
//        }
//    }
//
//
//    public void disable() {
//        if (!started.get()) {
//            log.error("Cannot disable Entry {} - not started yet", id);
//            return;
//        }
//
//        if (enabled.compareAndSet(true, false)) {
//            components
//                    .stream().filter(Component::isActive) // 只关闭激活的组件
//                    .forEach(Component::onDisable);
//        } else {
//            log.warn("Entry {} already disabled", id);
//        }
//    }
//
//
//    public boolean started() {
//        return started.get();
//    }
//
//
//    public boolean enabled() {
//        return enabled.get();
//    }
//
//
//    public void destroy() {
//        if(started.get()){
//            disable(); // 因该不会有人做，在disable里面调用destroy这种蠢事吧
//        } else {
//            log.warn("Entry {} already destroyed", id);
//            return;
//        }
//
//        if (started.compareAndSet(true, false)) {
//            components.forEach(Component::onDestroy);
//            components.clear();
//        }
//    }
//
//
//    public <T extends Component> T getOrAddComponent(Class<T> clz, Supplier<T> creator) {
//        Optional<T> opt = findComponent(clz);
//        if(opt.isEmpty()){
//            var obj = creator.get();
//            addComponent(obj);
//            return obj;
//        }
//        return opt.get();
//    }
//}