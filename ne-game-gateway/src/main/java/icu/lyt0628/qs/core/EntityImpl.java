package icu.lyt0628.qs.core;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.Assert;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Component;
import top.kzre.neframework.core.Entity;

import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
public class EntityImpl implements Entity {

    @Getter
    private final String id;
    private final ConcurrentLinkedDeque<Component> components = new ConcurrentLinkedDeque<>();
    private final AtomicBoolean started = new AtomicBoolean(false);
    private final AtomicBoolean enabled = new AtomicBoolean(false);

    public EntityImpl(String id) {
        Assert.hasText(id, "Entry ID cannot be null or empty");
        this.id = id;
    }


    @Override
    public <T> Mono<T> getComponentReactively(Class<T> clz) {
        return Flux.fromIterable(components)
                .filter(comp -> clz.isAssignableFrom(comp.getClass()))
                .next()  // 取第一个匹配的组件
                .map(clz::cast)
                .switchIfEmpty(Mono.error(() ->
                        new NoSuchElementException("No Component of type " + clz.getSimpleName() +
                                " available in entry " + id)
                ));
    }

    @Override
    public <T> boolean containsComponent(Class<T> clz) {
        return findComponent(clz).isPresent();
    }

    @Override
    public <T> T requireComponent(Class<T> clz) {
        Optional<T> optional = findComponent(clz);
        return optional.orElseThrow(() -> new IllegalStateException("No such component:" + clz.getName()));
    }

    @Override
    public <T> Optional<T> findComponent(Class<T> clz) {
        return components.stream()
                .filter(comp -> clz.isAssignableFrom(comp.getClass()))
                .findFirst()
                .map(clz::cast);
    }


    @Override
    public void addComponent(Component component) {
        Assert.notNull(component, "Component cannot be null");

        if (component instanceof ComponentBase comp) {
            components.add(component);
            comp.setEntity(this);

            // 自动触发生命周期方法
            triggerLifecycleMethods(comp);
        }
    }

    @Override
    public void destroyComponent(Component component) {
        assert component.getEntity() == this;
        component.onDestroy();
        this.components.remove(component);
    }

    private void triggerLifecycleMethods(ComponentBase comp) {
        if (started.get()) {
            comp.onStart();
            if (enabled.get()) {
                comp.onEnable();
            }
        }
    }

    @Override
    public void start() {
        if (started.compareAndSet(false, true)) {
            components.forEach(Component::onStart);
            enable();
        } else {
            log.warn("Entry {} already started", id);
        }
    }

    @Override
    public void enable() {
        if (!started.get()) {
            log.error("Cannot enable Entry {} - not started yet", id);
            return;
        }

        if (enabled.compareAndSet(false, true)) {
            components
                    .stream().filter(Component::isActive) // 只启动激活的组件
                    .forEach(Component::onEnable);
        } else {
            log.warn("Entry {} already enabled", id);
        }
    }

    @Override
    public void disable() {
        if (!started.get()) {
            log.error("Cannot disable Entry {} - not started yet", id);
            return;
        }

        if (enabled.compareAndSet(true, false)) {
            components
                    .stream().filter(Component::isActive) // 只关闭激活的组件
                    .forEach(Component::onDisable);
        } else {
            log.warn("Entry {} already disabled", id);
        }
    }

    @Override
    public boolean started() {
        return started.get();
    }

    @Override
    public boolean enabled() {
        return enabled.get();
    }


    @Override
    public void destroy() {
        if (started.get()) {
            disable(); // 因该不会有人做，在disable里面调用destroy这种蠢事吧
        } else {
            log.warn("Entry {} already destroyed", id);
            return;
        }

        if (started.compareAndSet(true, false)) {
            components.forEach(Component::onDestroy);
            components.clear();
        }
    }


}