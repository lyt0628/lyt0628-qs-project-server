package icu.lyt0628.qs.engine;

/**
 * TODO
 * 动画组件，用于控制组件的动画。
 * 现在的伤害检测方式是通知客户端行动，客户端检测，回传服务端
 * 等这个组件完成后，就可以完全放到服务端计算了。
 * 然后也可以添加一些复杂运动的技能了,
 * 会在离散的情况下，尽力保证自己的 RigidBody 不发生穿透
 *
 * 不能做懒，必须在服务器实现动画，要不然很多效果都没法做
 */
public class Animator extends ObjectBehaviourBase {
    private float deltaPosition;
    private float deltaRotation;
}
