package icu.lyt0628.qs.model.math;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Vector3 {
    public static final Vector3 zero = new Vector3(0, 0, 0);
    private float x;
    private float y;
    private float z;
}
