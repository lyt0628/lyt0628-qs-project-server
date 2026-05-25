package top.kzre.neframework.engine;

import icu.lyt0628.physics.api.math.Vector3;

import java.util.ArrayList;
import java.util.List;

/**
 * 网格数据，既包含 顶点和面索引，还包含蒙皮数据。
 * 我们不做渲染，不考虑子网格，不考虑uv.
 */
public class Mesh {
    private final List<Vector3> vertices;
    private final List<Integer> indices;


    public Mesh() {
//        this.boneWeights = new ArrayList<>();
        this.vertices = new ArrayList<>();
        this.indices = new ArrayList<>();
    }


    /**
     * 通过参数传入集合的形式，可以明确表明不会产生副作用.
     */
    public void getVertices(List<Vector3> vertices) {
        vertices.addAll(this.vertices);
    }

    /**
     * 这种设置方式不会留下副作用
     */
    public void setVertices(List<Vector3> vertices) {
        this.vertices.clear();
        this.vertices.addAll(vertices);
    }


    public void getIndices(List<Integer> indices) {
        indices.addAll(this.indices);
    }

    public void setIndices(List<Integer> indices) {
        this.indices.clear();
        this.indices.addAll(indices);
    }

//    public void getBoneWeights(List<BoneWeight> boneWeights){
//        boneWeights.addAll(this.boneWeights);
//    }
//
//    public void setBoneWeights(List<BoneWeight> boneWeights){
//        this.boneWeights.clear();
//        this.boneWeights.addAll(boneWeights);
//    }

    //
}
