package icu.lyt0628.qs.domain.character.domain.generic;

import icu.lyt0628.qs.domain.character.domain.CharacterProfile;

/**
 * 角色设计使用 MVC 模式
 * 当前这个类是角色的模型类，控制着角色的数据定义
 * 控制类是 GenericCharacterController, 负责对静态数据的控制
 * CharacterClient 则是负责对动态数据的控制，动态数据使用 ECS 模式实现
 * 有些控制同时涉及静态数据和动态数据，比如说切换武器
 * 既要修改角色的武器模型，也要等待实际角色装备和卸下武器，
 * 这种时候由 Controller主导
 * 有时候在背包等界面下操作是不需要表现的，需要额外准备一些消息
 *
 * 视图类就是 support 中的表现类
 *
 * GenericCharacter 是规定好领域模型的一类角色，实际中
 * 还可能产生其他角色模型，比如说为某些 BOSS 的角色模型。
 * GenericCharacter 基本上是为了玩家角色和简单角色准备的模型
 */
public interface GenericCharacterModel {
    /// 角色的能力属性，现在的model 只包含数据属性
    /// 没有包含封装视图层的属性，以及计算视图数据的领域规则
    /// 必须从这里的model 得到 ViewModel，然后绑定到 view 中

    /// 基础属性


    /**
     * 装备.
     */
    GenericCharacterEquipment getEquipment();
    void setEquipment(GenericCharacterEquipment equipment);

    /**
     * 魔法，
     */
    GenericCharacterMagic getMagic();
    void setMagic(GenericCharacterMagic magic);

    /**
     * 角色信息
     */
    CharacterProfile getProfile();
    void setProfile(CharacterProfile profile);

    // 获取移动的配置细节,或是基于这里的 Model 计算出来

}
