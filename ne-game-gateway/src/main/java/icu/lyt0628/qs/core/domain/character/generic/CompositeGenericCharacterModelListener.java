package icu.lyt0628.qs.core.domain.character.generic;

import java.util.ArrayList;
import java.util.List;

public class CompositeGenericCharacterModelListener implements GenericCharacterModelListener {
    private final List<GenericCharacterModelListener> listeners = new ArrayList<>();

    public void register(GenericCharacterModelListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public void unregister(GenericCharacterModelListener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    @Override
    public void onEvent(GenericCharacterModelEvent e, GenericCharacterModel model) {
        for (GenericCharacterModelListener listener : listeners) {
            listener.onEvent(e, model);
        }
    }
}
