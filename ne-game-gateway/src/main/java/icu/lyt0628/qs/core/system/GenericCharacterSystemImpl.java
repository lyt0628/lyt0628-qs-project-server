//package icu.lyt0628.qs.core.system;
//
//import icu.lyt0628.negame.core.combat.DamageType;
//import icu.lyt0628.qs.api.event_ack.GameEventFacade;
//import icu.lyt0628.qs.api.events.DamageResultEvent;
//import icu.lyt0628.qs.core.client.spawn.EntityManager;
//import icu.lyt0628.qs.core.domain.GameEntity;
//import icu.lyt0628.qs.core.domain.character.generic.GenericCharacter;
//import icu.lyt0628.qs.core.domain.character.generic.GenericCharacterEquipment;
//import icu.lyt0628.qs.core.domain.character.generic.GenericCharacterModel;
//import icu.lyt0628.qs.core.domain.combat.DamageFuncs;
//import icu.lyt0628.qs.core.domain.combat.SimpleAttackContext;
//import icu.lyt0628.qs.core.domain.item.UseWeaponSkillStage;
//import icu.lyt0628.qs.core.domain.item.Weapon;
//import icu.lyt0628.qs.core.domain.item.WeaponSkillContextImpl;
//import icu.lyt0628.qs.core.system.generic_character.GenericCharacterActionResult;
//import icu.lyt0628.qs.core.system.generic_character.GenericCharacterActionResultImpl;
//import icu.lyt0628.qs.core.system.generic_character.GenericCharacterActionResultType;
//import icu.lyt0628.qs.engine.GameObject;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//import reactor.core.publisher.Mono;
//import top.kzre.neframework.core.Entity;
//import top.kzre.negame.game.combat.service.CombatService;
//import top.kzre.negame.util.ClientEntityUtils;
//
//import java.util.ArrayList;
//import java.util.Optional;
//
//@Deprecated
//@Slf4j
//@Service
//public class GenericCharacterSystemImpl implements GenericCharacterSystem {
//    private final CombatService combatService;
//
//    public GenericCharacterSystemImpl(CombatService combatService) {
//        this.combatService = combatService;
//    }
//
//    @Override
//    public Mono<GenericCharacterActionResult> useWeaponLightAttack(Entity client, String entityId, String[] targets, UseWeaponSkillStage stage) {
//        return Mono.fromCallable(()->{
//            EntityManager entityMgr = client.requireComponent(EntityManager.class);
//            var go = entityMgr.getEntityx(entityId);
//            // 使用武器技能
//            Optional<GenericCharacter> genericCharacterOptional = go.findComponent(GenericCharacter.class);
//            if(genericCharacterOptional.isPresent()){
//                GenericCharacter character =  genericCharacterOptional.get();
//                GenericCharacterEquipment equipment = character.getModel().getEquipment();
//
//                Weapon weapon = equipment.getWeapon();
//                if(weapon == null){ // 如果没有装备武器没法使用武器技能 TODO: 空手制作为一个 Empty
//                    return new GenericCharacterActionResultImpl(GenericCharacterActionResultType.FAILED);
//                }
//                var aims = new ArrayList<GameEntity>();
//                for (String target : targets) {
//                    aims.add(entityMgr.getGameEntity(target));
//                }
//                WeaponSkillContextImpl weaponUseContext = new WeaponSkillContextImpl(aims, stage);
//                weapon.lightAttack(weaponUseContext);
//            }else { // 现在其他家伙我们给个默认的伤害函数
//                combatService.attack(client, entityId, targets, new SimpleAttackContext(
//                        DamageFuncs.attackPowerPercent(0.5f),
//                        (Math.random() < 0.3)? DamageType.CRITICAL : DamageType.NORMAL // 0.3 的暴击率
//                )).subscribe(damage->{
//                    GameEventFacade eventFacade = ClientEntityUtils.getEventFacade(client);
//                    eventFacade.send(DamageResultEvent.create(damage)).subscribe();
//                });
//            }
//
//
//
//            return (GenericCharacterActionResult)new GenericCharacterActionResultImpl(GenericCharacterActionResultType.SUCCESS);
//        }).onErrorResume((e->{
//
//            log.error(e.getMessage());
//            GenericCharacterActionResult ret = new GenericCharacterActionResultImpl(GenericCharacterActionResultType.FAILED);
//            return Mono.just(ret);
//        }));
//    }
//
//
//
//    /**
//     * 卸装角色武器
//     */
//    @Override
//    public Mono<Void> unequipWeapon(Entity client, String entityId){
//        return Mono.fromRunnable(()->{
//            EntityManager entityManager = client.requireComponent(EntityManager.class);
//            GameEntity entity = entityManager.getGameEntity(entityId);
//            var go = entity.getGameObject();
//
//            doUnequipWeapon(go);
//        });
//    }
//
//    /**
//     * 卸装角色武器
//     */
//    @Override
//    public Mono<Void> unequipWeapon(GameObject go){
//        return Mono.fromRunnable(()-> doUnequipWeapon(go));
//    }
//
//
//    private static void doUnequipWeapon(GameObject go) {
//        GenericCharacter modelHolder = go.requireComponent(GenericCharacter.class);
//        GenericCharacterModel model = modelHolder.getModel();
//        GenericCharacterEquipment equipment = model.getEquipment();
//        Weapon weapon = equipment.getWeapon();
//
//
//        if(weapon != null){
//            weapon.unequip();
//            equipment.setWeapon(null);
//        }
//    }
//}
