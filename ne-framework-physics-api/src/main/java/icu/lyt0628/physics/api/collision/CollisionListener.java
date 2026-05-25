package icu.lyt0628.physics.api.collision;

public interface CollisionListener {
    void onCollisionEnter(Collision collision);

    void onCollisionStay(Collision collision);

    void onCollisionExit(Collision collision);
}
