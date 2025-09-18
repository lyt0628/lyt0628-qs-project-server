package icu.lyt0628.qs.domain.character.domain.generic;

import icu.lyt0628.physics.api.math.Vector2;

/**
 * GenericCharacter 的行为对象
 * 提供像是装备武器，之类的影响模型细节的接口
 * Model 这里的持久化水平 得做到 高可用，每次变化都需要持久化
 *
 * System 控制流程进行，领域接口提供行为基础
 * System 不能替代domain， 那样子跟 事务脚本差不多了，可维护性不好
 * controller 和 model 都只是运行时，不负责持久化
 *
 * 在次之前，更重要的是把环境模型spawn到服务器中。 这个好麻烦.
 * 先用手头的故事点和表演来组织故事吧.
 *
 * TODO 完成 道具拾取的功能
 *
 *  * TODO 完善 katana 的技能脚本
 *  * TODO 完善 samurai 的游戏 ai
 * TODO 完成 翻滚 和 跳跃 两个动作
 * TODO 更新角色模型
 * TODO 设计 商人角色, 所谓的商人角色，无非是带有启动商店 ui 对话选项的 可交互npc罢了
 * TODO 制作第 恢复药水之类的道具

 * TODO 设计剧情线，并根据剧情线制作模型
 * TODO 设计第 2 个 角色，作为敌人
 *
 * 现在的目标是，在路边捡一个可拾取道具，血瓶。
 * 然后使用血瓶。进行回血。
 */
public interface GenericCharacterController {
    // 提升经验值

    // 切换武器

    // 切换其他防具

    // 装备某种魔法

    // 使用道具? 错，使用道具对于角色是动态数据由外部系统处理
    // 什么外部系统呢。。。 比如说直接调用。玩家视图。

    // 包装视图层，此外领域
    // 比如说，受击，需要给出受击的影响因素，
    // 决出受击的承受方式，击退距离，僵直时间，客户端还有受击动画

    /**
     * 从武器和其他什么状态取出数据，计算伤害表现的参数是system的职责，
     * controller 只要接受需要的参数进行表现就好
     *
     * 直接的细节设置是不可能的，对于受击，我们需要在中间在定义一层约定
     * 先定义影响受击的因素，
     * 然后给出根据这些因素查找受击配置的方法，
     * 然后给出受击类型和接受者类型的处理器
     *
     * 这个地方只能硬编码处理，没有其他方法
     *
     * @param direction 伤害的冲击方向
     * @param speed 击退速度
     * @param impactTime 伤害的冲击时间
     * @param stopTime 冲击后的僵直速度
     */
    void hit(Vector2 direction, float speed, float impactTime, float stopTime);

    /**
     * 设置移动方向，但是会根据领域数据
     * 设置移动速度，和根据耐力条限制移动速度
     */
    void setMoveDirection(Vector2 direction);

    /**
     * 还要给出翻滚速度之类的参数
     * @param direction 翻滚方向
     */
    void dodge(Vector2 direction);

    /**
     * 设置角色死亡状态，是关键状态，需要向客户端同步.
     * 比起 set ，命名为 动作比较合适
     */
    void die();

    // 不希望外部直接接触到model，一些关键状态还是通过 controller 来暴露
    boolean isDead();

    void beginExternalControl();
    void endExternalControl();
}