package icu.lyt0628.negame.core.combat;


public record CombatDataModel(
         float health,
         float mana,
         float attackPower,
         float magicPower,
         float defense,
         float magicDefense,
         float criticalRate
) {

    public CombatData toCombatData(){
        return new CombatData(health, mana, attackPower, magicPower,
                defense, magicDefense,health, mana, criticalRate);
    }
}
