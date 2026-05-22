package top.kzre.negame.world.prefab.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class SimpleComponent extends BehaviourModel {
    private final BehaviourType type;

    @Override
    public BehaviourType getType() {
        return type;
    }
}