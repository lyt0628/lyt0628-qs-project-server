package icu.lyt0628.physics.api.collision.shape;

import icu.lyt0628.physics.api.math.Vector3;

import java.util.List;

/**
 * 三角形网格数据， 物理系统不关心动画，所以没有蒙皮数据
 */
public interface MeshModel extends CollisionShapeModel {
    List<Vector3> getVertices();
    List<Integer> getIndices ();
}