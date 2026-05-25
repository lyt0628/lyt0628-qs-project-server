package icu.lyt0628.physics.api.collision;

import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.rigid.RigidBody;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;


@NoArgsConstructor
@AllArgsConstructor
@Getter
public class RaycastResultImpl implements RaycastResult {
    private RigidBody rigidBody;
    private Vector3 point;
    private Vector3 normal;

    @Override
    public boolean isHit() {
        return rigidBody != null;
    }
}
