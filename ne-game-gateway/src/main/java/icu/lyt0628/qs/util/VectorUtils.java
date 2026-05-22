package icu.lyt0628.qs.util;

import icu.lyt0628.physics.api.math.Vector2;
import icu.lyt0628.physics.api.math.Vector2Interface;
import icu.lyt0628.physics.api.math.Vector3;

public class VectorUtils {

    public static Direction findMainDirection(Vector3 v){
        return findMainDirection(new Vector2(v.getX(), v.getZ()));
    }

    public static Direction findMainDirection(Vector2Interface v){
        Direction direction;
        if (v.getX() < 0) // 左边
        {
            if (v.getY() < 0) // 左后
            {
                if (Math.abs(v.getX()) > Math.abs(v.getY()))
                {
                    direction = Direction.LEFT;
                }
                else
                {
                    direction = Direction.BACK;
                }
            }
            else // 左前
            {
                if (Math.abs(v.getX()) > Math.abs(v.getY()))
                {
                    direction = Direction.LEFT;
                }
                else
                {
                    direction = Direction.FORWARD;
                }
            }
        }
        else // 右边
        {
            if (v.getY() < 0) // 右后
            {
                if (Math.abs(v.getX()) > Math.abs(v.getY()))
                {
                    direction = Direction.RIGHT;
                }
                else
                {
                    direction = Direction.BACK;
                }
            }
            else // 右前
            {
                if (Math.abs(v.getX()) > Math.abs(v.getY()))
                {
                    direction = Direction.RIGHT;
                }
                else
                {
                    direction = Direction.FORWARD;
                }
            }
        }

        return direction;
    }
}
