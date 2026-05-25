package icu.lyt0628.qs.core.domain.combat;

import icu.lyt0628.negame.core.combat.CombatEffect;
import icu.lyt0628.negame.core.combat.CombatEffectType;

public abstract class CombatEffectBase implements CombatEffect {
    protected final String id;
    protected final boolean permanent;
    protected final float value;
    protected final CombatEffectType type;
    protected float remainingTime;

    /**
     * 构造一个非永久效果。
     *
     * @param id       效果配置ID
     * @param duration 持续时间（秒），若为永久效果请使用另一个构造器
     * @param value    效果数值
     * @param type     效果类型
     */
    public CombatEffectBase(String id, float duration, float value, CombatEffectType type) {
        this.id = id;
        this.remainingTime = duration;
        this.permanent = false;
        this.value = value;
        this.type = type;
    }

    /**
     * 构造一个永久效果。
     *
     * @param id    效果配置ID
     * @param value 效果数值
     * @param type  效果类型
     */
    public CombatEffectBase(String id, float value, CombatEffectType type) {
        this.id = id;
        this.remainingTime = 0f;
        this.permanent = true;
        this.value = value;
        this.type = type;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public float getRemainingTime() {
        return remainingTime;
    }

    @Override
    public void setRemainingTime(float time) {
        if (!permanent) {
            this.remainingTime = time;
        }
    }

    @Override
    public boolean isPermanent() {
        return permanent;
    }

    @Override
    public float getValue() {
        return value;
    }

    @Override
    public CombatEffectType getType() {
        return type;
    }

}