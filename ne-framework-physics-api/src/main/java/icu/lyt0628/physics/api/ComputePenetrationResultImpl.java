package icu.lyt0628.physics.api;


import icu.lyt0628.physics.api.math.Vector3;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class ComputePenetrationResultImpl implements ComputePenetrationResult {
    private boolean isPenetration;
    private Vector3 direction;
    private float distance;

}
