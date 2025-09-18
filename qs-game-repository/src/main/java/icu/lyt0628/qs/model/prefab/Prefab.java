package icu.lyt0628.qs.model.prefab;

import jakarta.annotation.security.DenyAll;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.annotation.Id;

import java.util.ArrayList;
import java.util.List;

@ToString
@NoArgsConstructor
@DenyAll
@Data
@EqualsAndHashCode // id 也是需要被关注的数据
//@EqualsAndHashCode(exclude = "id")
public class Prefab {
    /**
     * 预制体的 id.
     * 对于归属于玩家的数据，需要动态修改的这些，
     * 关注点分离更重要，因为考虑的时候周期长
     * 但是对于世界怪物，Boss 之类的设计完后就不必修改了
     * 预制体集合关注点显得更合适
     *
     */
    @Id
    private String id;

    /**
     * 物体的变换是否永远不变，像是地形，建筑物之类的
     */
    private boolean isStatic;

    /**
     * 组件数据
     */
    private List<BehaviourModel> components = new ArrayList<>();
    /**
     * 子级结构
     */
    private List<Prefab> children = new ArrayList<>();
}
