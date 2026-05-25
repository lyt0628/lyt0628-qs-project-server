package icu.lyt0628.qs.core.domain.item;

import icu.lyt0628.qs.core.domain.GameEntity;
import icu.lyt0628.qs.core.domain.character.support.BehaviourModuleSpec;
import lombok.extern.slf4j.Slf4j;

/**
 * 使用模组约定进行行为的武器
 * action1 用于装备武器
 * action2 用于卸装武器
 * action3 用于 轻攻击技能
 * action4 用于重攻击技能
 * action5 用于受击通知
 * action6 用于提交攻击对象（TEMP）
 */
@Slf4j
public class SimpleModuleWeapon extends WeaponBase {
    private static final String EXTENDED_STATE_HIT_TARGETS = "targets";
    private final BehaviourModuleSpec module;

    // 行为模组内部的容器，用于解藕 Domain 和 逻辑
    public SimpleModuleWeapon(String id, WeaponModel model, BehaviourModuleSpec module) {
        super(id, model);
        this.module = module;
        module.setContext(this);
        // 向 module 的 extendedState 输入武器的信息,像是等级, 属性之类的 实例级别的信息.
    }

    @Override
    public boolean equip() {
        // TODO 提供强制装备武器的接口，无需检查
        module.action1();
        Boolean isOk = (Boolean) module.getExtendedState().get("ok");
        if (isOk) {
            return true;
        } else {
            log.info("equip weapon failed. entityId={}", getId());
        }
        return false;
    }


    @Override
    public void unequip() {
        module.action2();
    }

    /**
     * 代价扣除什么的应当是脚本的行动,因为太细节了.
     * 另外的方案是外部的处理器来解决.
     */
    @Override
    public void lightAttack(WeaponSkillContext context) {
        // 需要把 Context 传递进去
        if (context.getStage() == UseWeaponSkillStage.COMMIT) {
            // 向行为模组提交伤害检测结果，TODO，用服务器检测替代
            module.getExtendedState().put(EXTENDED_STATE_HIT_TARGETS,
                    context.getTargets().stream().map(GameEntity::getEntityId).toList());

            module.action6();
        } else {
            module.action3();

        }

    }

    // 用于伤害计算的沙盒方法

    /**
     * 对受击单位造成攻击力的 n% 的伤害.
     * 这种描述的攻击方式
     *
     * @param percent 攻击比例
     */
    public void attackPercent(float percent) {

    }

    /**
     * 固定伤害攻击.
     *
     * @param damage 伤害值
     */
    public void attackFix(float damage) {

    }
}
