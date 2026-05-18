package top.kzre.negame.game.player.component;

import icu.lyt0628.qs.core.ComponentBase;
import icu.lyt0628.qs.core.Disposable;
import icu.lyt0628.qs.core.domain.item.Prop;
import icu.lyt0628.qs.core.domain.item.Weapon;
import icu.lyt0628.qs.core.domain.magic.Magic;
import lombok.Getter;
import lombok.Setter;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@Component
@Scope("prototype")
public class PlayerEquipmentComponent extends ComponentBase implements PlayerEquipment, Disposable {

    // TODO 移动到配置文件
    private static final int WEAPON_SLOT_COUNT = 3;   // 武器槽位数量
    private static final int PROP_SLOT_COUNT = 8;     // 道具槽位数量

    private List<Weapon> weapons = new ArrayList<>();
    private List<Prop> props = new ArrayList<>();
    private List<Magic> magics = new ArrayList<>();

    private int currentWeaponIndex = -1;

    @Override
    public void setPropSlot(int slot, Prop prop) {
        while (props.size() <= slot) {
            props.add(null);
        }
        props.set(slot, prop);
    }

    @Override
    public Prop getProp(int slot) {
        if (slot < 0 || slot >= props.size()) {
            return null;
        }
        return props.get(slot);
    }

    @Override
    public void setWeaponSlot(int slotIndex, Weapon weapon) {
        while (weapons.size() <= slotIndex) {
            weapons.add(null);
        }
        weapons.set(slotIndex, weapon);
    }

    @Override
    public Weapon getWeapon(int slotIndex) {
        if (slotIndex < 0 || slotIndex >= weapons.size()) {
            return null;
        }
        return weapons.get(slotIndex);
    }

    @Override
    public void switchWeapon() {
        if (weapons == null || weapons.isEmpty()) {
            currentWeaponIndex = -1;
            return;
        }

        int total = weapons.size();
        // 如果当前索引无效，尝试找到第一个非空武器
        if (currentWeaponIndex < 0 || currentWeaponIndex >= total) {
            for (int i = 0; i < total; i++) {
                if (weapons.get(i) != null) {
                    currentWeaponIndex = i;
                    return;
                }
            }
            currentWeaponIndex = -1;
            return;
        }

        // 从下一个位置开始循环查找非空武器
        int start = currentWeaponIndex;
        for (int offset = 1; offset <= total; offset++) {
            int idx = (start + offset) % total;
            if (weapons.get(idx) != null) {
                currentWeaponIndex = idx;
                return;
            }
        }

        // 没有其他武器，将当前索引设为 -1
        currentWeaponIndex = -1;
    }

    @Override
    public Weapon getCurrentWeapon() {
        if (currentWeaponIndex >= 0 && currentWeaponIndex < weapons.size()) {
            return weapons.get(currentWeaponIndex);
        }
        return null;
    }


    @Override
    public void dispose() {
        for (Prop prop : props) {
            if (prop != null) prop.dispose();
        }
        props.clear();

        for (Weapon weapon : weapons) {
            if (weapon != null) weapon.dispose();
        }
        weapons.clear();

        for (Magic magic : magics) {
            if (magic != null) magic.dispose();
        }
        magics.clear();
    }
}