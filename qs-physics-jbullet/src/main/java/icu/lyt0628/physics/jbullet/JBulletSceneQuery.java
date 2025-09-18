package icu.lyt0628.physics.jbullet;

import com.bulletphysics.collision.dispatch.CollisionWorld;
import lombok.Getter;
import lombok.Setter;

import javax.vecmath.Vector3f;

@Getter
@Setter
public class JBulletSceneQuery  {
    CollisionWorld world;

//    @Override
//    public RaycastInfo castRay(IVector3 point, IVector3 direction, float maxDistance) {
//        var queryCB = new RaycastQueryCallBack();
//        JBulletVector3  vecPoint = (JBulletVector3) point;
//        JBulletVector3 vecDir = (JBulletVector3) direction;
//        var p = vecPoint.getInternal();
//        var dir = vecDir.getInternal();
//        var p2 = new Vector3f();
//
//        VectorUtil.add(p2 , p, dir);
//
//        world.rayTest(p, p2, queryCB);
//        return null;
//    }


    static class RaycastQueryCallBack extends CollisionWorld.RayResultCallback
    {

        @Override
        public float addSingleResult(CollisionWorld.LocalRayResult localRayResult, boolean b) {
            return 0;
        }
    }
}
