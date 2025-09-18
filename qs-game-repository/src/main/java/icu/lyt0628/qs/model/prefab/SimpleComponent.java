package icu.lyt0628.qs.model.prefab;

import lombok.*;


@EqualsAndHashCode(callSuper = true)
@RequiredArgsConstructor
@Data
public class SimpleComponent extends BehaviourModel{
    private final PrefabBehaviourType type;
}
