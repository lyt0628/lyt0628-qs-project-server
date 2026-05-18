package icu.lyt0628.qs.api.dto;


import icu.lyt0628.qs.model.item.WeaponImplementType;
import icu.lyt0628.qs.model.item.WeaponType;
import lombok.Data;

/**
 *
 */
@Data
public final class WeaponDto {
    private String classId;
    private WeaponImplementType implementType; // 服务器和客户端使用的约定是同一种实现逻辑
    private WeaponType type;
    private String description;
    private String image;
    private String prefab;
    private Integer level;
    private String module;
}
