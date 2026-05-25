package icu.lyt0628.qs.core.domain.character.generic;

import icu.lyt0628.qs.core.domain.character.GameCharacter;
import icu.lyt0628.qs.core.domain.character.Leveling;

/**
 * 角色设计使用 MVC 模式
 * 当前这个类是角色的模型类，控制着角色的数据定义
 * 控制类是 GenericCharacterController, 负责对静态数据的控制
 * CharacterClient 则是负责对动态数据的控制，动态数据使用 ECS 模式实现
 * 有些控制同时涉及静态数据和动态数据，比如说切换武器
 * 既要修改角色的武器模型，也要等待实际角色装备和卸下武器，
 * 这种时候由 Controller主导
 * 有时候在背包等界面下操作是不需要表现的，需要额外准备一些消息
 * <p>
 * 视图类就是 support 中的表现类
 * <p>
 * GenericCharacter 是规定好领域模型的一类角色，实际中
 * 还可能产生其他角色模型，比如说为某些 BOSS 的角色模型。
 * GenericCharacter 基本上是为了玩家角色和简单角色准备的模型
 */
public interface GenericCharacterModel extends GameCharacter, Leveling {
    /// 角色的能力属性，现在的model 只包含数据属性
    /// 没有包含封装视图层的属性，以及计算视图数据的领域规则
    /// 必须从这里的model 得到 ViewModel，然后绑定到 view 中

    /// 基础属性

    GenericCharacterEquipment getEquipment();

    // TODO 这个应在放在 ui 数据上，而不是 角色模型上
    GenericCharacterMagic getMagic();


    // 运行时数据 TODO 死亡的同步移动到model
    boolean isDead();

    void setDead(boolean isDead);

    /**
     * 获取角色等级，根据 talent 计算 combater 的时候有用
     */
    int getLevel();

    void setLevel(int level);

    void addListener(GenericCharacterModelListener listener);

    void removeListener(GenericCharacterModelListener listener);
}
