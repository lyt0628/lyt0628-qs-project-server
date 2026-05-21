package icu.lyt0628.qs.core.domain.item;

import icu.lyt0628.qs.core.Disposable;
import icu.lyt0628.qs.model.item.ItemType;

/**
 * Item 的Doamin 和 Modle 是分别定义的
 * 模型和 domain 的关注点差别太大了.
 * 现在的社区游戏大部分都是在贩卖角色, 但不得不承认,就故事性而言, 角色确实很重要.
 * 没角色设定的游戏确实没什么故事表现力. 角色要有, 但不希望作为 主要系统出现,
 * 要视觉小说ポイ.
 * 武器，上衣, 下衣，鞋子， 这些东西应该作为数据提供出来才行。装备的逻辑由 System 实现
 * 物品本身没有装备的概念，
 *
 */
public interface Item extends Disposable {
    String getId();
    String getClassId();

    /**
     * 提供这种枚举类类别辨识接口的原因是为了持久化和避免反射
     */
    ItemType getItemType();

}
