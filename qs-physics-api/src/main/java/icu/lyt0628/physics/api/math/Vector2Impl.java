package icu.lyt0628.physics.api.math;

import lombok.*;

@Getter
@With
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode
public class Vector2Impl implements Vector2{
    private float x;
    private float y;

    public static Vector2 zero = new Vector2Impl(0, 0);

    @Override
    public Vector2 normalized() {

        var x = getX();
        var y = getY();
        float norm = (float)((double)1.0f / Math.sqrt((double)(x * x + y * y)));
        x *= norm;
        y *= norm;

        return new Vector2Impl(x, y);
    }

    @Override
    public Vector2 scale(float v) {
        return new Vector2Impl(x * v, y * v);
    }

    @Override
    public float magnitude() {
        if(x==0 && y == 0){
            return 0;
        }
        return (float) Math.sqrt(x * x + y * y);
    }
}
