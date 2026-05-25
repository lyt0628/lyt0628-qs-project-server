package icu.lyt0628.qs.core;


import lombok.Getter;
import lombok.Setter;
import top.kzre.neframework.core.Component;
import top.kzre.neframework.core.Entity;


@Getter
public class ComponentBase implements Component {

    @Setter
    private Entity entity;

    private boolean active = true;

    @Override
    public void onStart() {

    }

    @Override
    public void onEnable() {

    }

    @Override
    public void onDisable() {

    }

    @Override
    public void onDestroy() {

    }

    @Override
    public void setActive(boolean b) {
        if (active == b) {
            return;
        }
        active = b;

        Entity e = getEntity();
        if (e == null) {
            return;
        }


        if (b) { // 如果设置为启动
            if (e.started() && e.enabled()) { //可运行就立即启动
                onEnable();
            }
        } else { // 如果设置为禁用
            if (e.started() && e.enabled()) { // 在运行就直接禁用
                onDisable();
            }
        }
    }


}
