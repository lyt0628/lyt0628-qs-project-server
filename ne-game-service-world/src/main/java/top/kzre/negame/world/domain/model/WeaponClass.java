package top.kzre.negame.world.domain.model;

import lombok.Data;

/**
 * 武器类
 */
@Data
public class WeaponClass {

    private String moduleId;
    private transient WeaponClassModule module;
}
