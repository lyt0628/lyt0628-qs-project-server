package icu.lyt0628.physics.jbullet;

import icu.lyt0628.physics.api.PhysicWorld;
import icu.lyt0628.physics.api.PhysicsDomainFactory;

public class JBulletDomainFactory implements PhysicsDomainFactory {
    @Override
    public PhysicWorld createWorld() {
        return new JBulletPhysicWorld();
    }

}
