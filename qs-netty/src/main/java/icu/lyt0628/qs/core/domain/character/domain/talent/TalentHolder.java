package icu.lyt0628.qs.core.domain.character.domain.talent;

public interface TalentHolder {
    Talent getTalent();
    // TODO 监听器，负责从 talent 自动计算 combater
}