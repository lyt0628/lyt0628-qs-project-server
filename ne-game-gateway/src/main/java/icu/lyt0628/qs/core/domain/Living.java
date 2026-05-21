package icu.lyt0628.qs.core.domain;

/**
 * 表示游戏中，所有有生命的，会死亡的对象
 */
public interface Living {
    /**
     * 通知该对象死亡
     */
    void die();

    /**
     * 判断该对象是否死亡
     */
    boolean isDead();
}
