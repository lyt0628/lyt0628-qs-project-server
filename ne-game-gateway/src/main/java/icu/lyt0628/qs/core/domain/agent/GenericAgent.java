package icu.lyt0628.qs.core.domain.agent;

/**
 * 基于黑板模式的 gameai 建模
 * TODO 接下来把战斗的模式做好
 * <p>
 * 1. 把人物的模型欢乐
 * 2. 武器用自己的规范
 * 3. 完善基本运动控制
 * 4. 完善服务器技能脚本
 * 5. 设计几个 ai monster
 * <p>
 * <p>
 * 做好 Ui
 * <p>
 * TODO 基于烘焙的自动寻路
 */
public interface GenericAgent {
    GenericAgentBrain getBrain();

    GenericAgentContext getContext();
}
