package top.kzre.negame.world.domain.model;

import lombok.extern.slf4j.Slf4j;

/**
 * 武器实例.
 * 注意，我们使用领域驱动，充血模型.
 */
@Slf4j
public class WeaponInstance implements Weapon {

    private transient WeaponClass weaponClass;

    @Override
    public void lightAttack() {
        WeaponStrategy strategy = weaponClass.getStrategy();
        if (strategy == null) {
            log.error("weapon strategy is null.");
            return;
        }

        strategy.lightAttack();
    }
}
