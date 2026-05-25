package icu.lyt0628.physics.api;


import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.Vector3;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.With;


@AllArgsConstructor
@Getter
@With
public class TransformImpl implements Transform {
    Vector3 position;
    Quaternion rotation;
    Vector3 scale;

    public TransformImpl() {
        position = Vector3.zero;
        rotation = Quaternion.identity;
        scale = Vector3.one;
    }

    public TransformImpl(Vector3 v) {
        position = v;
        rotation = Quaternion.identity;
        scale = Vector3.one;
    }
}
