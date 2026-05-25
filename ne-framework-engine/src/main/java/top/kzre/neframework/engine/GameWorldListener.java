package top.kzre.neframework.engine;

public interface GameWorldListener {
    /**
     * 世界即将更新前调用（在一次 update 开始时）
     *
     * @param world    游戏世界实例
     * @param timeStep 本次更新时间步长（毫秒）
     */
    void beforeUpdate(GameWorld world, long timeStep);

    /**
     * 世界更新完成后调用（在一次 update 结束时）
     *
     * @param world    游戏世界实例
     * @param timeStep 本次更新时间步长（毫秒）
     */
    void afterUpdate(GameWorld world, long timeStep);
}
