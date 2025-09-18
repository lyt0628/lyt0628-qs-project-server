package icu.lyt0628.qs.domain.character.domain.generic;

import icu.lyt0628.physics.api.math.Vector2;
import icu.lyt0628.physics.api.math.Vector2Impl;
import icu.lyt0628.qs.domain.character.view.generic.GenericCharacterViewFacade;

public class GenericCharacterControllerImpl implements GenericCharacterController{
    private final GenericCharacterModel model;
    private final GenericCharacterViewFacade viewFacade;

    private static final float SPEED_FACTOR = 5.7f;

    public GenericCharacterControllerImpl(GenericCharacterModel model, GenericCharacterViewFacade viewFacade) {
        this.model = model;
        this.viewFacade = viewFacade;
    }

    @Override
    public void hit(Vector2 direction, float speed, float impactTime, float stopTime) {
        viewFacade.setHitImpactDirection(direction);
        viewFacade.setHitImpactSpeed(speed);
        viewFacade.setHitImpactTime(impactTime);
        viewFacade.setHitStopTime(stopTime);
        viewFacade.hit();
    }

    @Override
    public void setMoveDirection(Vector2 moveDirection) {
        moveDirection = new Vector2Impl(Math.clamp(moveDirection.getX(), -1, 1), Math.clamp(moveDirection.getY(), -1, 1));

        // 根据领域设置速度
        moveDirection = moveDirection.scale(SPEED_FACTOR);

        viewFacade.setMoveDirection(moveDirection);
    }

    @Override
    public void dodge(Vector2 direction) {
        viewFacade.setDodgeVelocity(direction);

        viewFacade.dodge();
    }

    @Override
    public void die() {
        if(isDead()) {
            return;
        }

        viewFacade.setDead(true);
    }

    @Override
    public boolean isDead() {
        return viewFacade.isDead();
    }

    @Override
    public void beginExternalControl() {
        viewFacade.beginExternalControl();
    }

    @Override
    public void endExternalControl() {
        viewFacade.endExternalControl();
    }
}
