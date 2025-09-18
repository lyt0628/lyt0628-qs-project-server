package icu.lyt0628.physics.api;

import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.QuaternionImpl;
import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.math.Vector3Impl;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.With;


@AllArgsConstructor
@Getter
@With
public class TransformImpl implements Transform{
    Vector3 position;
    Quaternion rotation;

    public TransformImpl(){
        position = Vector3Impl.zero;
        rotation = QuaternionImpl.identity;
    }

    public TransformImpl(Vector3 v){
        position = v;
        rotation = QuaternionImpl.identity;
    }
}
