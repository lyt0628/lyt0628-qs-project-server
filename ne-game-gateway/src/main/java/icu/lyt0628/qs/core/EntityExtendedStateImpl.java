package icu.lyt0628.qs.core;


import java.util.HashMap;
import java.util.Map;


public class EntityExtendedStateImpl extends ComponentBase implements EntityExtendedState {
    private final Map<Object, Object> map = new HashMap<>();

    @Override
    public <T> void put(Object key, T value) {
        map.put(key, value);
    }

    @Override
    public boolean containsKey(Object key) {
        return map.containsKey(key);
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T get(Object key) {
        return (T) map.get(key);
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T remove(Object key) {
        return (T) map.remove(key);
    }
}
