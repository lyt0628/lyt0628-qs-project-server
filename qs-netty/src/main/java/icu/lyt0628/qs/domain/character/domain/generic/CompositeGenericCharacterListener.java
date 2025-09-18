package icu.lyt0628.qs.domain.character.domain.generic;

import java.util.ArrayList;
import java.util.List;

public class CompositeGenericCharacterListener
    implements GenericCharacterListener {
    private final List<GenericCharacterListener> listeners = new ArrayList<>();

    public void register(GenericCharacterListener listener){
        if(listener != null){
            listeners.add(listener);
        }

    }
    public void unregister(GenericCharacterListener listener){
        if(listener != null){
            listeners.remove(listener);
        }
    }
}
