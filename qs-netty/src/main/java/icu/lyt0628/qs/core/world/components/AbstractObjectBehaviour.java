package icu.lyt0628.qs.core.world.components;

import lombok.Getter;
import lombok.Setter;

public abstract class AbstractObjectBehaviour implements ObjectBehaviour {
    @Getter @Setter
    private GameObject gameObject;
    private boolean enabled = true;

    @Override
    public void start() {

    }

    @Override
    public void update() {

    }

    @Override
    public void onDestroy() {

    }

    @Override
    public void enable() {
        if(!enabled){
            enabled = true;
            onEnable();
        }
    }

    protected abstract void onEnable();
    protected abstract void  onDisable();

    @Override
    public void disable() {
        if(enabled){
            enabled = false;
            onDisable();
        }
    }

    @Override
    public boolean enabled() {
        return enabled;
    }

}
