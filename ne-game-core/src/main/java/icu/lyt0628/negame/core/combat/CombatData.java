package icu.lyt0628.negame.core.combat;



import lombok.With;


@With
public record CombatData(
        float health,
        float mana,
        float attackPower,
        float magicPower,
        float defense,
        float magicDefense,
        float maxHealth,
        float maxMana,
        float criticalRate
) {


}
