package icu.lyt0628.qs.domain.entityfactory;

import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.domain.character.domain.generic.GenericCharacterController;
import icu.lyt0628.qs.domain.character.domain.generic.GenericCharacterControllerHolder;
import icu.lyt0628.qs.domain.character.domain.generic.GenericCharacterControllerSyncProxy;
import icu.lyt0628.qs.domain.character.domain.generic.config.builder.DefaultGenericCharacterBuilder;
import icu.lyt0628.qs.domain.character.view.support.*;
import icu.lyt0628.qs.domain.combat.CombaterHolderBehaviour;
import icu.lyt0628.qs.domain.combat.CombaterImpl;
import icu.lyt0628.qs.model.story.NoSuchStoryPointException;
import icu.lyt0628.qs.service.CombaterService;
import icu.lyt0628.qs.service.GenericCharacterService;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/**
 * 这里的角色构建是基于查表的，请务必不要在前面的预制体上添加
 * 重复组件
 */
@Component
public class GenericCaracterEntityFactory implements EntityFactory {
    private final ApplicationContext context;
    private final GenericCharacterService genericCharacterService;
    private final CombaterService combaterService;

    public GenericCaracterEntityFactory( ApplicationContext context, GenericCharacterService genericCharacterService, CombaterService combaterService) {
        this.context = context;
        this.genericCharacterService = genericCharacterService;
        this.combaterService = combaterService;

    }

    @Override
    public Mono<Void> initializeEntity(EntityContext meta) {

        return genericCharacterService
                .getGenericCharacterByEntityRid(meta.getEntityRid())
                .switchIfEmpty(Mono.error(new NoSuchStoryPointException(meta.getEntityId())))
                .flatMap(character -> {
                    GameObject gameObject = meta.getGameObject();

                    var characterBuilder = new DefaultGenericCharacterBuilder();
                    // 基本角色构建
                    characterBuilder.configBehaviours()
                            .behaviour(()->context.getBean(CharacterLocomotionView.class))
                            .behaviour(()->context.getBean(BehaviourExtensionView.class))
                            .behaviour(()->context.getBean(CharacterDodgeView.class))
                            .behaviour(()->context.getBean(CharacterHitView.class))
                            .behaviour(()->context.getBean(CharacterExternalView.class));


                    // 武器的构建依赖于， BehaviourExtensionView， 必须在角色构建完之后才能使用添加
//                    String weaponId = character.getWeaponId();
//                    if(Strings.isNotBlank(weaponId)){
//                        characterBuilder.configEquipment()
//                                .weapon((go)-> weaponFactoryFacade.getWeaponInstance(weaponId, go));
//                    }
                    // 根据 weaponModel 构建 Weapon

                    return characterBuilder.getCharacter(gameObject)
                            .flatMap(c->{

                                GenericCharacterController controller = c.getComponent(GenericCharacterControllerHolder.class).getController();
                                c.addComponent(new GenericCharacterControllerSyncProxy(controller));

                                // 战斗数据组件构建

                                // TODO 考虑预制体的组件进行覆盖
                                if(character.isCombater()){
                                    return combaterService.getCombaterByEntityRid(meta.getEntityRid())
                                            .doOnNext(combater -> {
                                                var comberHolder = context.getBean(CombaterHolderBehaviour.class);
                                                comberHolder.setCombater(new CombaterImpl(
                                                        combater.getHealth(),combater.getMana(),combater.getAttackPower(),combater.getMagicPower(),
                                                        combater.getDefence(),combater.getMagicDefence(),
                                                        combater.getHealth(),combater.getMana()));
                                                c.addComponent(comberHolder); // 这里还不能启动
                                            }).then();
                                }else {
                                    return Mono.empty();
                                }
                            });
        });
    }

}
