package icu.lyt0628.qs.core.domain.story.story_point;

/**
 * 默认的故事点，会执行默认的故事点行为
 * 过场如果修改了状态，那么修改后的状态服务器可知，直接在这里执行就好
 */
public abstract class StoryPointModule implements StoryPoint {


    // TODO 提供沙盒方法

    /**
     * 基于玩家 一个预设好的武器的clone
     */
    public void addPlayerWeapon(String weaponId) {
        // TODO 给予一个 weapon 的 clone 或者是 一个全新的0级武器
    }

    /**
     * 给玩家仓库添加物品
     */
    public void addPlayerProp(String propId) {

    }

    /**
     * 给玩家增加经验
     */
    public void addPlayerExp(long exp) {

    }

}
