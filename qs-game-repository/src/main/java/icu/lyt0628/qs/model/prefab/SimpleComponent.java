package icu.lyt0628.qs.model.prefab;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;


@EqualsAndHashCode(callSuper = true)
@RequiredArgsConstructor
@Data
public class SimpleComponent extends BehaviourModel {
    private final BehaviourType type;
}
