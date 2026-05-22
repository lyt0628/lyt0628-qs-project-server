package top.kzre.negame.world.prefab.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@EqualsAndHashCode
public class Prefab {
    private String id;
    private boolean isStatic;
    private List<BehaviourModel> components = new ArrayList<>();
    private List<Prefab> children = new ArrayList<>();
}