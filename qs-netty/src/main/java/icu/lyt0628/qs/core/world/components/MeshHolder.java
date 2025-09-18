package icu.lyt0628.qs.core.world.components;

import com.bulletphysics.util.ObjectArrayList;
import icu.lyt0628.physics.api.collision.shape.MeshModel;
import icu.lyt0628.physics.api.collision.shape.MeshModelImpl;
import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.math.Vector3Impl;
import icu.lyt0628.qs.core.Mesh;
import lombok.Getter;
import lombok.Setter;

/**
 * TODO 处理网格数据外，还要加载蒙皮数据
 * 核心部分不要依赖 spring.
 */
@Setter
@Getter
public class MeshHolder extends ObjectBehaviourBase {
    // 还是不要直接的物理引擎的适配层放进来好
    // 需要读取网格数据来建立Mesh, 现在先随便建立一个网格
    private MeshModel meshModel;

    private Mesh mesh;

    public MeshHolder(){
        // 生成顶点
        ObjectArrayList<Vector3> vertices = new ObjectArrayList<>();
        ObjectArrayList<Integer> indices = new ObjectArrayList<>();

        vertices.add(new Vector3Impl(-0.001f, -0.001f, -0.001f));
        vertices.add(new Vector3Impl(0.001f, -0.001f, -0.001f));
        vertices.add(new Vector3Impl(0.001f, 0.001f, -0.001f));
        vertices.add(new Vector3Impl(-0.001f, 0.001f, -0.001f));
        vertices.add(new Vector3Impl(-0.001f, -0.001f, 0.001f));
        vertices.add(new Vector3Impl(0.001f, -0.001f, 0.001f));
        vertices.add(new Vector3Impl(0.001f, 0.001f, 0.001f));
        vertices.add(new Vector3Impl(-0.001f, 0.001f, 0.001f));

        // 立方体三角形索引 (12个三角形)
        int[] cubeIndices = {
                // 底面
                0, 1, 2,  0, 2, 3,
                // 顶面
                4, 6, 5,  4, 7, 6,
                // 前面
                0, 3, 7,  0, 7, 4,
                // 后面
                1, 5, 6,  1, 6, 2,
                // 左面
                0, 4, 5,  0, 5, 1,
                // 右面
                3, 2, 6,  3, 6, 7
        };

        // 添加索引到列表
        for (int index : cubeIndices) {
            indices.add(index);
        }
        meshModel = new MeshModelImpl(vertices, indices);
    }
}
