package icu.lyt0628.qs.core.domain.item;

import icu.lyt0628.qs.model.item.ArmorSlot;
import icu.lyt0628.qs.model.item.ArmorType;

/**
 * Armor 和武器不同，没有行为，所以直接作为值类型实现就好
 */
public interface Armor {
     String getId();
     String getClassId();
     int getLevel();
     int getExp();
     ArmorSlot getSlot();
     ArmorType getArmorType();
     
     float getHealthPercent();
     float getDefencePercent();
     float getMagicDefencePercent();

     void upgrade(int exp, ArmorLevelCfg cfg);
}
