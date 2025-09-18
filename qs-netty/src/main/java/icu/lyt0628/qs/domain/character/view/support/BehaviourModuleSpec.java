package icu.lyt0628.qs.domain.character.view.support;

import icu.lyt0628.qs.util.Disposable;

import java.util.Dictionary;

public interface BehaviourModuleSpec extends Disposable {
    int action1();
    int action2();
    int action3();
    int action4();
    int action5();
    int action6();
    Dictionary<Object, Object> getExtendedState();
}
