package icu.lyt0628.qs.domain.item.weapon;

import icu.lyt0628.qs.domain.GameEntity;
import icu.lyt0628.qs.domain.item.UseWeaponSkillStage;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@AllArgsConstructor
@Data
public class WeaponSkillContextImpl implements WeaponSkillContext {

    private List<GameEntity> targets;

    private UseWeaponSkillStage stage;
}
