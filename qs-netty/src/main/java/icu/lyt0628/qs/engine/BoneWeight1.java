package icu.lyt0628.qs.engine;

import lombok.*;

/**
 * 表示影响某个顶点的某个骨骼
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode
public class BoneWeight1 {
    private float boneWeight;
    private int boneIndex;
}
