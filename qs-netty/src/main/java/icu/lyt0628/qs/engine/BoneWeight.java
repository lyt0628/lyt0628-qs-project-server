package icu.lyt0628.qs.engine;

import lombok.*;

/**
 * 骨骼权重。关联 骨骼，顶点以及影响.
 * 表示影响某个顶点的四个骨骼
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode
public class BoneWeight {
    private int boneIndex0;
    private int boneIndex1;
    private int boneIndex2;
    private int boneIndex3;
    private float boneWeight0;
    private float boneWeight1;
    private float boneWeight2;
    private float boneWeight3;
}
