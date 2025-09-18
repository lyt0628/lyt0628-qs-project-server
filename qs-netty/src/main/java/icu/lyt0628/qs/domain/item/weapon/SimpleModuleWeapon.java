package icu.lyt0628.qs.domain.item.weapon;

import icu.lyt0628.qs.domain.GameEntity;
import icu.lyt0628.qs.domain.character.view.support.BehaviourModuleSpec;
import icu.lyt0628.qs.domain.item.UseWeaponSkillStage;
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
public class SimpleModuleWeapon extends WeaponAdapter {
    private static final String EXTENDED_STATE_HIT_TARGETS= "targets";
    private final BehaviourModuleSpec module;
    // 行为模组内部的容器，用于解藕 Domain 和 逻辑
    public SimpleModuleWeapon(String id, WeaponModel model, BehaviourModuleSpec module) {
        super(id, model);
        this.module = module;

        // 向 module 的 extendedState 输入武器的信息,像是等级, 属性之类的 实例级别的信息.
    }

    @Override
    public void equip() {
        int code = module.action1();
    }

    @Override
    public void unequip() {
        int code = module.action2();
    }

    /**
     * 代价扣除什么的应当是脚本的行动,因为太细节了.
     * 另外的方案是外部的处理器来解决.
     *
     *
     */
    @Override
    public void lightAttack(WeaponSkillContext context) {
        // 需要把 Context 传递进去
        if(context.getStage() == UseWeaponSkillStage.COMMIT){
            // 向行为模组提交伤害检测结果，TODO，用服务器检测替代
            module.getExtendedState().put(EXTENDED_STATE_HIT_TARGETS,
                    context.getTargets().stream().map(GameEntity::getEntityId).toList());

            // TODO 取消返回值,所有的数据通过 extendedState 传递就好

            var code = module.action6();
        }else {
            var code = module.action3();
            // TODO 检查 code 扣除代价
        }

    }




}
