package icu.lyt0628.qs.domain.player;

import icu.lyt0628.qs.common.ecs.ComponentBase;
import icu.lyt0628.qs.domain.item.Prop;
import icu.lyt0628.qs.domain.item.Weapon;
import icu.lyt0628.qs.util.Disposable;
import lombok.Getter;
import lombok.Setter;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 在连接范围提供 PlayerEquipment
 */
@Setter
@Getter
@Component
@Scope("prototype")
public class PlayerEquipmentHolderBehaviour extends ComponentBase implements Disposable {

    private PlayerEquipment playerEquipment;




    @Override
    public void dispose() {
        ///  释放原先资源
        if(playerEquipment !=null){
            List<Prop> props = playerEquipment.getProps();
            for (Prop prop : props) {
                prop.dispose();
            }
            List<Weapon> rightWeapons = playerEquipment.getRightWeapons();
            for (Weapon weapon : rightWeapons) {
                weapon.dispose();
            }
        }
    }
}
