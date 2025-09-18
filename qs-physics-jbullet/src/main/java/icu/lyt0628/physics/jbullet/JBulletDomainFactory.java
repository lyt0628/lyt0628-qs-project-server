package icu.lyt0628.physics.jbullet;

import icu.lyt0628.physics.api.PhysicWorld;
import icu.lyt0628.physics.api.PhysicsDomainFactory;
import icu.lyt0628.physics.api.Transform;
import icu.lyt0628.physics.api.math.*;

import javax.vecmath.Quat4f;
import javax.vecmath.Vector2f;
import javax.vecmath.Vector3f;

public class JBulletDomainFactory implements PhysicsDomainFactory {
    @Override
    public PhysicWorld createWorld() {
        return new JBulletPhysicWorld();
    }

}
