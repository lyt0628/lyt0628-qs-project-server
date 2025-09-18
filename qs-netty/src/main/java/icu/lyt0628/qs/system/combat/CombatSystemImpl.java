package icu.lyt0628.qs.system.combat;

import icu.lyt0628.physics.api.math.Vector2Impl;
import icu.lyt0628.qs.client.spawn.GameEntityManager;
import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.constant.Messages;
import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.domain.GameEntity;
import icu.lyt0628.qs.domain.character.domain.generic.GenericCharacterController;
import icu.lyt0628.qs.domain.character.domain.generic.GenericCharacterControllerHolder;
import icu.lyt0628.qs.domain.character.domain.generic.GenericCharacterControllerSyncProxy;
import icu.lyt0628.qs.domain.combat.Combater;
import icu.lyt0628.qs.domain.combat.CombaterHolder;
import icu.lyt0628.qs.util.ClientEntityUtils;
import icu.lyt0628.qs.util.messager.Messager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * TODO 伤害计算
 * TODO 受击僵直
 * TODO 翻滚无敌
 * TODO
 */
@Slf4j
@Service
public class CombatSystemImpl implements CombatSystem {

    @Override
    public void setHp(GameObject gameObject, float newHp){
        CombaterHolder combaterHolder = gameObject.getComponent(CombaterHolder.class);
        Combater combater = combaterHolder.getCombater();
        newHp = Math.clamp(newHp, 0, combater.maxHealth());
        Combater newCombater = combater.withHealth(newHp);
        combaterHolder.setCombater(newCombater);
    }

    public void changeHp(GameObject gameObject, float hpDelta){
        CombaterHolder combaterHolder = gameObject.getComponent(CombaterHolder.class);
        Combater combater = combaterHolder.getCombater();
        float newHp = combater.health() + hpDelta;
        newHp = Math.clamp(newHp , 0, combater.maxHealth());
        Combater newCombater = combater.withHealth(newHp);
        combaterHolder.setCombater(newCombater);
    }

    @Override
    public void attack(Entity client, String entityId, String[] targetIds, AttackContext context) {
        // 获取攻击者和被攻击者
        GameEntityManager entityMgr = client.getComponent(GameEntityManager.class);
        GameEntity entity = entityMgr.getGameEntity(entityId);

        // 获取攻击者数据
        GameObject go = entity.getGameObject();
        CombaterHolder combaterHolder = go.getComponent(CombaterHolder.class);
        Combater combater = combaterHolder.getCombater();


        // 解析攻击

        // 进行攻击数据变化
        for (String targetId : targetIds) {
            GameEntity target = entityMgr.getGameEntity(targetId);
            GameObject targetGo = target.getGameObject();
            CombaterHolder targetCombaterHolder = targetGo.getComponent(CombaterHolder.class);
            Combater targetCombater = targetCombaterHolder.getCombater();
            float newHp = targetCombater.health() - 20;
            newHp = Math.clamp(newHp, 0, targetCombater.maxHealth());
            Combater newCombater = targetCombater.withHealth(newHp);

            targetCombaterHolder.setCombater(newCombater);

            // 通知 CombatAwake 回调, 如果仅仅靠回调的话无法明确的获取上下文，这里必须由系统硬编码完成

            // 伤害是简单动作，不用通知客户端，客户端会预测表现
            // 现在，对象类别不多，我们直接调用目标动作就好后面可能需要一层分发
            if(targetGo.containsComponent(GenericCharacterControllerHolder.class)){
                GenericCharacterControllerHolder controllerHolder = targetGo.getComponent(GenericCharacterControllerHolder.class);
                GenericCharacterController controller = controllerHolder.getController();
                // TODO 从领域对象中获取受击数据,如果获取受击数据呢，两个选项，先往后放，这个比较复杂
                // 一是经由system api 的参数传递
                // 二是查找
                // 这个击退什么的速度完全是由脚本硬编码的，所以使用api传递比较合适
                // 预先注册的查找好像也不错，考虑到我们有许多不同的目标类型，还是查找比较方便
                // 比如说方向，数据源头是检测碰撞的家伙，也就是脚本自身
                // 脚本同时持有自身和目标，状态比较复杂，怎么说都是脚本传递好
                // 那么方法就选 一了，那么如何准备 api 合适
                controller.hit(Vector2Impl.zero, 1.0f, 0.25f, 0.5f);
            }

            // 现在考虑这个中间层


            log.info("entity={}, hp={}", targetId, newHp);
            if(newHp <= 0){

                // 死亡是关键动作，通过同步代理进行动作
                if(targetGo.containsComponent(GenericCharacterControllerSyncProxy.class)){
                    var controller = targetGo.getComponent(GenericCharacterControllerSyncProxy.class);
                    // 到底为什么这个消息发不出去
                    controller.die();
                }


                // 通知外部死亡
                Messager messager = ClientEntityUtils.getMessager(client);
                // 战斗者死亡消息，被击杀者id， 击杀者id
                messager.broadcast(Messages.MESSAGE_COMBATER_DIE, target.getEntityId(), entityId);
            }
        }
    }
}
