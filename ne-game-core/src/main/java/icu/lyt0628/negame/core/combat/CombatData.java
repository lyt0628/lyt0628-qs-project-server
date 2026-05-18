package icu.lyt0628.negame.core.combat;


import lombok.With;

@With
public record CombatData(
        float health,
        float mana,
        float attackPower,
        float magicPower,
        float defence,
        float magicDefence,
        float maxHealth,
        float maxMana,
        float criticalRate
) {


    @Override
    public String toString() {
        return "CombaterImpl[" +
                "health=" + health + ", " +
                "mana=" + mana + ", " +
                "attackPower=" + attackPower + ", " +
                "magicPower=" + magicPower + ", " +
                "defencePercent=" + defence + ", " +
                "magicDefencePercent=" + magicDefence + ", " +
                "maxHealth=" + maxHealth + ", " +
                "maxMana=" + maxMana +
                "criticalRate=" + criticalRate +']';
    }

}
