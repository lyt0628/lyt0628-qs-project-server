package icu.lyt0628.qs.core.domain.item;



public record ArmorLevelImpl(
        int exp,
        float healthPercent,
        float defencePercent,
        float magicDefencePercent
) implements ArmorLevel {
}
