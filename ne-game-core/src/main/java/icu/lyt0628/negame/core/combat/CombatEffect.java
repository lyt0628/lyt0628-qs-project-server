package icu.lyt0628.negame.core.combat;

public interface CombatEffect {
    String getId();                     // 效果唯一标识（配置ID）

    float getRemainingTime();           // 当前剩余时间（秒）

    void setRemainingTime(float time);  // 由系统调用更新

    boolean isPermanent();              // 是否永久

    float getValue();                   // 效果数值（如增伤 0.2）

    CombatEffectType getType();               // BUFF/DEBUFF/SPECIAL

    // 生命周期回调
    void onApply();      // 添加时调用（修改属性等）

    void onRemove(String entityId);     // 移除时调用（恢复属性）

    void onUpdate(String entityId, float deltaTime);
}