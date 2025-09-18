package icu.lyt0628.physics.api.collision.shape;

public interface CapsuleModel extends CollisionShapeModel {
    /**
     * 胶囊体上下半圆的半径
     */
    float getRadius();

    /**
     * 胶囊体的高度， 包括中间的圆柱和上下两个半圆的高度
     */
    float getHeight();
}
