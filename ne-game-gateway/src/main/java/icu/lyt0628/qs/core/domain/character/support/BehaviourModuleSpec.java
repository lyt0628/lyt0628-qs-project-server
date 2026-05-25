package icu.lyt0628.qs.core.domain.character.support;

import icu.lyt0628.qs.core.Disposable;

import java.util.Dictionary;

public interface BehaviourModuleSpec extends Disposable {

    // TODO 暴露一些 关于角色的数据，比如实体id之类的，用来 debug
    boolean isValid();

    void action1();

    void action2();

    void action3();

    void action4();

    void action5();

    void action6();

    Dictionary<Object, Object> getExtendedState();

    void setContext(Object context);
}
