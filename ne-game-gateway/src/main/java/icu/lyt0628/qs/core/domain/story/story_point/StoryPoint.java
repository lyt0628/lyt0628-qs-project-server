package icu.lyt0628.qs.core.domain.story.story_point;

/**
 * 服务器的故事点实体，作用是执行到达某故事点的变更
 * 数据相关的
 * 比如果，到达某故事点时给玩家某些物品，提升玩家 exp 之类的行为
 * 对于视图相关的就由 依赖倒置的方式来完成
 * <p>
 * TODO 地区判断，方式是将地形映射到地图纹理，纹理上使用遮罩来进行判断
 * <p>
 * 放弃一个故事一个对象的处理，统一处理，也就是直接用系统/服务做逻辑就好
 * <p>
 * TODO 服装切换，道具的装备装备时候的显示
 * 现阶段
 * 装备除了武器外，不做显示。角色服装不可切换，和角色是直接绑定的
 * TODO 骨骼的 裤装，裙装规格设定
 */
public interface StoryPoint {
    /**
     * 进入故事点,执行故事点的行动，返回判定结果，system根据判定结果修改数据库记录，然后对实体进行刷新
     */
    void entry(StoryPointContext context);

    /**
     * 完成故事点
     */
    void exit(StoryPointContext context);
}
