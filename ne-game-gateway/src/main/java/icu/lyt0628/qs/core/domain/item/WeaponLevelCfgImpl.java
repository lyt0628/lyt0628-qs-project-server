package icu.lyt0628.qs.core.domain.item;

import java.util.Map;

public record WeaponLevelCfgImpl(Map<Integer, WeaponLevel> levelMap) implements WeaponLevelCfg {
}
