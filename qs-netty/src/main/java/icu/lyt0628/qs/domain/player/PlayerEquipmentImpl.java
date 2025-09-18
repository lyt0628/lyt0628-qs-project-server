package icu.lyt0628.qs.domain.player;

import icu.lyt0628.qs.domain.item.Prop;
import icu.lyt0628.qs.domain.item.Weapon;
import icu.lyt0628.qs.domain.magic.Magic;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 玩家随身携带的武器，可在大世界中直接切换
 * Player 操控的 GenericCharacter
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlayerEquipmentImpl implements PlayerEquipment{
    private List<Weapon> leftWeapons = new ArrayList<>();
    private List<Weapon> rightWeapons = new ArrayList<>();
    private List<Prop> props = new ArrayList<>();
    private List<Magic> magics = new ArrayList<>();

    @Override
    public int getRightWeaponSlotCount() {
        return 0;
    }

    @Override
    public void setProp(int slot, Prop prop) {

    }

    @Override
    public Prop getProp(int slot) {
        return null;
    }

    @Override
    public void setRightWeapon(int slot, Weapon weapon) {

    }

    @Override
    public Weapon getRightWeapon(int slot) {
        return null;
    }

    @Override
    public int getPropSlotCount() {
        return 0;
    }
}
