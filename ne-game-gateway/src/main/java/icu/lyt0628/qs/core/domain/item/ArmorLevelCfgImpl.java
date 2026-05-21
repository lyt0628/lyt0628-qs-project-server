package icu.lyt0628.qs.core.domain.item;

import java.util.Map;


public record ArmorLevelCfgImpl(Map<Integer, ArmorLevel> levelMap) implements ArmorLevelCfg {
}
