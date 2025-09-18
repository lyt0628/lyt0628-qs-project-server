package icu.lyt0628.qs.api.dto;

import lombok.Data;

@Data
public class CombaterSyncEventDto {
    private String entityId;
    private float health;
    private float mana;
    private float attackPower;
    private float magicPower;
    private float defence;
    private float magicDefence;
    private float maxHealth;
    private float maxMana;
}
