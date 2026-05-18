package icu.lyt0628.qs.core.domain.item;

import icu.lyt0628.qs.core.domain.GameEntity;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@AllArgsConstructor
@Data
public class WeaponSkillContextImpl implements WeaponSkillContext {

    private List<GameEntity> targets;

    private UseWeaponSkillStage stage;
}
