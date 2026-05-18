package icu.lyt0628.qs.core.system.player;

import top.kzre.neframework.core.Entity;
import top.kzre.negame.game.player.component.PlayerEquipment;

//@Service
public class PlayerEquipmentSystemImpl implements PlayerEquipmentSystem {
    @Override
    public void useProp(Entity client, int index) {
        PlayerEquipment equipment = client.requireComponent(PlayerEquipment.class);
        var props = equipment.getProps();
        var prop = props.get(index);
        prop.use();
        // 如果道具是消耗品，删除仓库中的记录

    }

    @Override
    public void setProp(Entity client, int index, String propClassId) {
        // 设置槽位时候，需要把对应的行为模组一起建立出来
    }

    @Override
    public void armLeftWeapon(Entity client, int index) {

    }

    @Override
    public void setLeftWeapon(Entity client, int index, String weaponId) {

    }

    @Override
    public void armRightWeapon(Entity client, int index) {

    }

    @Override
    public void setRightWeapon(Entity client, int index, String weaponId) {

    }

    @Override
    public void armBackWeapon(Entity client) {

    }

    @Override
    public void setBackWeapon(Entity client, String weaponId) {

    }
}
