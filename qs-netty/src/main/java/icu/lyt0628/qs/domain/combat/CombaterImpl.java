package icu.lyt0628.qs.domain.combat;


import lombok.With;

@With
public record CombaterImpl(float health, float mana, float attackPower, float magicPower, float defence,
                           float magicDefence, float maxHealth, float maxMana)
        implements Combater {


    @Override
    public String toString() {
        return "CombaterImpl[" +
                "health=" + health + ", " +
                "mana=" + mana + ", " +
                "attackPower=" + attackPower + ", " +
                "magicPower=" + magicPower + ", " +
                "defence=" + defence + ", " +
                "magicDefence=" + magicDefence + ", " +
                "maxHealth=" + maxHealth + ", " +
                "maxMana=" + maxMana + ']';
    }

}
