package top.kzre.negame.world.ecs;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.BitSet;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Component
public class ComponentTypeRegistryImpl implements ComponentTypeRegistry {

    // 按名称查找键
    private final Map<String, ComponentKey<?>> nameToKey = new ConcurrentHashMap<>();
    // 按 Class 查找键
    private final Map<Class<? extends EcsComponent>, ComponentKey<?>> classToKey = new ConcurrentHashMap<>();
    // 全局位索引分配
    private final AtomicInteger nextBit = new AtomicInteger(0);

    @Override
    public <T extends EcsComponent> void register(ComponentKey<T> key) {
        if (nameToKey.containsKey(key.name())) {
            return;
        }
        int bitIndex = nextBit.getAndIncrement();
        BitSet mask = new BitSet();
        mask.set(bitIndex);
        key.setMaskBits(mask);
        nameToKey.put(key.name(), key);
        classToKey.put(key.componentClass(), key);
        log.info("Registered component: {} -> bit {}", key.name(), bitIndex);
    }

    @Override
    public BitSet maskOf(ComponentKey<?> key) {
        ComponentKey<?> registered = nameToKey.get(key.name());
        return registered == null ? new BitSet() : registered.maskBits();
    }

    @Override
    public BitSet combineMasks(ComponentKey<?>... keys) {
        BitSet combined = new BitSet();
        for (ComponentKey<?> key : keys) {
            ComponentKey<?> registered = nameToKey.get(key.name());
            if (registered != null) {
                combined.or(registered.maskBits());
            }
        }
        return combined;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T extends EcsComponent> ComponentKey<T> getKey(Class<T> componentClass) {
        return (ComponentKey<T>) classToKey.get(componentClass);
    }
}