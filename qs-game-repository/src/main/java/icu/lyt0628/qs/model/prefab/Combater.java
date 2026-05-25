package icu.lyt0628.qs.model.prefab;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Combater extends BehaviourModel {
    /**
     * 生命值
     */
    private float health;
    /**
     * 魔力值
     */
    private float mana;
    /**
     * 攻击力
     */
    private float attackPower;
    /**
     * 魔法攻击力
     */
    private float magicPower;
    /**
     * 防御力
     */
    private float defence;
    /**
     * 魔法防御力
     */
    private float magicDefence;

    @Override
    public BehaviourType getType() {
        return BehaviourType.COMBATER;
    }
}
