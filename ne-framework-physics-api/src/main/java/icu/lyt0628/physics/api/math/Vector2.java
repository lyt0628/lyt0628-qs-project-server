package icu.lyt0628.physics.api.math;

import lombok.*;

@Getter
@With
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode
public final class Vector2 implements Vector2Interface {
    public static Vector2Interface zero = new Vector2(0, 0);
    private float x;
    private float y;

    @Override
    public Vector2Interface normalized() {

        var x = getX();
        var y = getY();
        float norm = (float) ((double) 1.0f / Math.sqrt((double) (x * x + y * y)));
        x *= norm;
        y *= norm;

        return new Vector2(x, y);
    }

    @Override
    public Vector2Interface scale(float v) {
        return new Vector2(x * v, y * v);
    }

    @Override
    public float magnitude() {
        if (x == 0 && y == 0) {
            return 0;
        }
        return (float) Math.sqrt(x * x + y * y);
    }
}
