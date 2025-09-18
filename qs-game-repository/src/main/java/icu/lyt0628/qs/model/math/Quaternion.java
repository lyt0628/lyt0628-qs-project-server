package icu.lyt0628.qs.model.math;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Quaternion {
    private float x;
    private float y;
    private float z;
    private float w;

    public static final Quaternion identity = new Quaternion(0, 0, 0, 1);
}
