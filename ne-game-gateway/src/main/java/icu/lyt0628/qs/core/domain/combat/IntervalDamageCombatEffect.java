//package icu.lyt0628.qs.core.domain.combat;
//
//import top.kzre.neframework.core.Entity;
//import top.kzre.negame.game.combat.service.CombatService;
//
/// **
// * 间隔一定时长造成伤害的战斗效果（例如：烧伤、中毒）。
// */
//public class IntervalDamageCombatEffect extends CombatEffectBase {
//    private final Entity client;
//    private final CombatService combatService;
//    private final float tickInterval;   // 伤害间隔（秒）
//    private float accumulator;          // 累计时间
//
//    /**
//     * 构造一个间隔伤害效果。
//     * @param id           效果配置ID
//     * @param duration     持续时间（秒）
//     * @param value        每次伤害的数值
//     * @param type         效果类型（通常为 DEBUFF）
//     * @param client       客户端实体，用于获取游戏世界管理器
//     * @param tickInterval 伤害触发间隔（秒）
//     */
//    public IntervalDamageCombatEffect(String id, float duration, float value, CombatEffectType type,
//                                      Entity client, CombatService combatService, float tickInterval) {
//        super(id, duration, value, type);
//        this.client = client;
//        this.combatService = combatService;
//        this.tickInterval = tickInterval;
//        this.accumulator = 0f;
//    }
//
//    @Override
//    public void onApply() {
//        // 可选：立即造成一次伤害
//        // 若需要立即生效，可取消注释下面的代码
//        // if (targetEntityId != null) applyDamage(targetEntityId);
//    }
//
//    @Override
//    public void onRemove(String entityId) {
//        // 效果移除时的清理工作（本效果无需额外操作）
//    }
//
//    @Override
//    public void onUpdate(String entityId, float deltaTime) {
//        if (entityId == null) return;
//        accumulator += deltaTime;
//        if (accumulator >= tickInterval) {
//            applyDamage(entityId);
//            accumulator -= tickInterval;
//        }
//    }
//
//    private void applyDamage(String targetEntityId) {
//        combatService.takeDamage(client, targetEntityId, new Damage(getValue())).subscribe();
//    }
//}