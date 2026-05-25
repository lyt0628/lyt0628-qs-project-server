package icu.lyt0628.qs.core.client.ecs;

/**
 * GameSystem 的抽象基类，提供默认实现。
 * 子类可以覆盖需要的方法，无需重复编写基础逻辑。
 */
public abstract class GameSystemBase implements GameSystem {

    protected GameSystemManager manager;
    private boolean enabled = true;

    @Override
    public void init(GameSystemManager manager) {
        this.manager = manager;
    }

    /**
     * 默认空实现，子类按需覆盖。
     *
     * @param deltaTime 距离上一帧的时间间隔（秒）
     */
    @Override
    public void update(float deltaTime) {
        // 子类实现具体逻辑
    }

    @Override
    public void destroy() {
        // 子类可覆盖进行清理
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}