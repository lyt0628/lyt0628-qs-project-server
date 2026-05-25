package icu.lyt0628.physics.jbullet;

import icu.lyt0628.physics.api.collision.Collision;
import icu.lyt0628.physics.api.collision.CollisionListener;

import java.util.LinkedList;
import java.util.List;

public class CompositeCollisionListener implements CollisionListener {
    private final List<CollisionListener> listeners;

    public CompositeCollisionListener() {
        listeners = new LinkedList<>();
    }

    public void register(CollisionListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public void unregister(CollisionListener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    @Override
    public void onCollisionEnter(Collision collision) {
        for (CollisionListener listener : listeners) {
            listener.onCollisionEnter(collision);
        }
    }

    @Override
    public void onCollisionStay(Collision collision) {
        for (CollisionListener listener : listeners) {
            listener.onCollisionStay(collision);
        }
    }

    @Override
    public void onCollisionExit(Collision collision) {
        for (CollisionListener listener : listeners) {
            listener.onCollisionExit(collision);
        }
    }
}
