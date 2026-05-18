package icu.lyt0628.qs.core.domain.item;

public record WeaponLevelImpl(
        int exp,
        float attackPower,
        float attackPercent,
        float magicPower,
        float magicPercent,
        float criticalRate
)
        implements WeaponLevel {

    @Override
    public String toString() {
        return "WeaponLevelImpl[" +
                "attackPower=" + attackPower + ", " +
                "attackPercent=" + attackPercent + ", " +
                "magicPower=" + magicPower + ", " +
                "magicPercent=" + magicPercent + ", " +
                "criticalRate=" + criticalRate + ']';
    }

}
