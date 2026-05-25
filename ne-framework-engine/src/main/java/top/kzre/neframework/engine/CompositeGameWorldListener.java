package top.kzre.neframework.engine;

import java.util.ArrayList;
import java.util.List;

public class CompositeGameWorldListener implements GameWorldListener {
    private final List<GameWorldListener> listeners = new ArrayList<>();

    public void register(GameWorldListener listener) {
        if (listener != null) {
            this.listeners.add(listener);
        }
    }

    public void unregister(GameWorldListener listener) {
        if (listener != null) {
            this.listeners.remove(listener);
        }
    }

    @Override
    public void beforeUpdate(GameWorld world, long timeStep) {
        for (GameWorldListener listener : listeners) {
            listener.beforeUpdate(world, timeStep);
        }
    }

    @Override
    public void afterUpdate(GameWorld world, long timeStep) {
        for (GameWorldListener listener : listeners) {
            listener.afterUpdate(world, timeStep);
        }
    }
}
