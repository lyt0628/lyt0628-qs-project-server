package icu.lyt0628.qs.model.math;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class Transform {
    private Vector3 pos;
    private Quaternion rot;
}
