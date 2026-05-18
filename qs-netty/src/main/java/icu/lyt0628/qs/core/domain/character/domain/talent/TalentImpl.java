package icu.lyt0628.qs.core.domain.character.domain.talent;


public record TalentImpl(
        int strength,
        int vitality,
        int intelligence,
        int dexterity,
        int spirit,
        int luck
) implements Talent {
}