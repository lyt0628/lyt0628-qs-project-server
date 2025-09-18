package icu.lyt0628.qs.system;

import icu.lyt0628.qs.client.player.PlayerCharacterHolder;
import icu.lyt0628.qs.client.player.PlayerHolder;
import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.domain.character.domain.generic.GenericCharacterEquipment;
import icu.lyt0628.qs.domain.character.domain.generic.GenericCharacterModel;
import icu.lyt0628.qs.domain.character.domain.generic.GenericCharacterModelHolder;
import icu.lyt0628.qs.domain.item.Prop;
import icu.lyt0628.qs.domain.item.Weapon;
import icu.lyt0628.qs.domain.item.prop.factory.PropFactoryFacade;
import icu.lyt0628.qs.domain.item.weapon.factory.WeaponFactoryFacade;
import icu.lyt0628.qs.domain.player.PlayerEquipment;
import icu.lyt0628.qs.domain.player.PlayerEquipmentHolderBehaviour;
import icu.lyt0628.qs.domain.player.PlayerEquipmentImpl;
import icu.lyt0628.qs.domain.util.ClientHolder;
import icu.lyt0628.qs.model.player.Player;
import icu.lyt0628.qs.service.PlayerEquipmentService;
import icu.lyt0628.qs.service.PlayerInventoryService;
import icu.lyt0628.qs.util.ClientEntityUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Service
public class PlayerEquipmentSystemImpl implements PlayerEquipmentSystem {
    private final ApplicationContext context;
    private final PlayerInventoryService playerInventoryService;
    private final WeaponFactoryFacade weaponFactoryFacade;
    private final PropFactoryFacade propFactoryFacade;
    private final PlayerEquipmentService playerEquipmentService;

    public PlayerEquipmentSystemImpl(ApplicationContext context, PlayerInventoryService playerInventoryService, WeaponFactoryFacade weaponFactoryFacade, PropFactoryFacade propFactoryFacade, PlayerEquipmentService playerEquipmentService) {
        this.context = context;
        this.playerInventoryService = playerInventoryService;
        this.weaponFactoryFacade = weaponFactoryFacade;
        this.propFactoryFacade = propFactoryFacade;
        this.playerEquipmentService = playerEquipmentService;
    }

    @Override
    public Mono<Void> initialize(Entity client, GameObject gameObject) {
        return Mono.defer(()->{
            String playerId = ClientEntityUtils.getPlayerId(client);

            PlayerEquipmentHolderBehaviour playerEquipmentHolder;
            if(client.containsComponent(PlayerEquipmentHolderBehaviour.class)){
                playerEquipmentHolder = client.getComponent(PlayerEquipmentHolderBehaviour.class);
            }else {
                playerEquipmentHolder = context.getBean(PlayerEquipmentHolderBehaviour.class);
                client.addComponent(playerEquipmentHolder);
            }

            return playerEquipmentService.getPlayerEquipment(playerId)
                    .flatMap(model->{
                        PlayerEquipmentImpl equipment = new PlayerEquipmentImpl();
                        model.getRightWeapons().add("lyt0628-weapon-001");
                        // 初始化右手武器
                        Mono<Void> rightWeaponsMono = Flux.fromIterable(model.getRightWeapons())
                                .flatMap(weaponId -> weaponFactoryFacade.getWeaponInstance(weaponId, gameObject))
                                .collectList()
                                .doOnNext(equipment::setRightWeapons)
                                .then();

                        // 初始化道具
                        Mono<Void> propsMono = Flux.fromIterable(model.getProps())
                                .flatMap(propId -> propFactoryFacade.getProp(propId, gameObject))
                                .collectList()
                                .doOnNext(equipment::setProps)
                                .then();
                        return rightWeaponsMono.then(propsMono)
                                .then(Mono.just(equipment));
                    })
                    .doOnNext(playerEquipmentHolder::setPlayerEquipment)
                    .then();
        });

    }

    /**
     * 由客户端发起的装备武器
     */
    @Override
    public Mono<Void> equipRightWeapon(Entity client, int slot, String weaponId){
        return Mono.fromRunnable(()->{
            PlayerCharacterHolder characterHolder = client.getComponent(PlayerCharacterHolder.class);
            GameObject go = characterHolder.getCharacter();
            PlayerEquipmentHolderBehaviour playerEquipmentHolderBehaviour = client.getComponent(PlayerEquipmentHolderBehaviour.class);
            doEquipWeapon(go, slot, playerEquipmentHolderBehaviour, weaponId);
        });
    }

    @Override
    public Mono<Void> unequipRightWeapon(Entity client) {
        return Mono.fromRunnable(()->{
            PlayerCharacterHolder characterHolder = client.getComponent(PlayerCharacterHolder.class);
            GameObject go = characterHolder.getCharacter();
            doUnequipRightWeapon(go);
        });
    }

    /**
     * 由实体上下文发起的装备武器行为
     */
    @Override
    public Mono<Void> equipRightWeapon(GameObject go, int slot, String weaponId){
        return Mono.fromRunnable(()->{
            ClientHolder clientHolder = go.getComponent(ClientHolder.class);
            Entity client = clientHolder.getClient();
            PlayerEquipmentHolderBehaviour playerEquipmentHolderBehaviour = client.getComponent(PlayerEquipmentHolderBehaviour.class);
            doEquipWeapon(go, slot,playerEquipmentHolderBehaviour, weaponId);
        });
    }

    private static void  doUnequipRightWeapon(GameObject go){
        // 玩家上下文下,角色就是指 GenericCharacter
        GenericCharacterModelHolder modelHolder = go.getComponent(GenericCharacterModelHolder.class);
        GenericCharacterModel characterModel = modelHolder.getCharacterModel();
        GenericCharacterEquipment equipment = characterModel.getEquipment();

        // 卸装原本武器
        var current = equipment.getWeapon();
        if(current != null){
            current.unequip();
        }
        equipment.setWeapon(null); // TODO 空对象模式
    }

    private static void doEquipWeapon(GameObject go, int slot,PlayerEquipmentHolderBehaviour playerEquipmentHolderBehaviour, String weaponId) {
        // 玩家上下文下,角色就是指 GenericCharacter
        GenericCharacterModelHolder modelHolder = go.getComponent(GenericCharacterModelHolder.class);
        GenericCharacterModel characterModel = modelHolder.getCharacterModel();
        GenericCharacterEquipment equipment = characterModel.getEquipment();

        // 卸装原本武器
        var current = equipment.getWeapon();
        if(current != null){
            current.unequip();
        }

        PlayerEquipment playerEquipment = playerEquipmentHolderBehaviour.getPlayerEquipment();
        var rightWeapons = playerEquipment.getRightWeapons();
        Weapon weapon = rightWeapons.get(slot);
//        assert Objects.equals(weapon.getId(), weaponId);

        // 装备新武器
        equipment.setWeapon(weapon);
        weapon.equip();

    }

    @Override
    public Mono<Void> setRightWeaponSlot(Entity client, int slot, String weaponId){
        return Mono.defer(()->{
            PlayerEquipmentHolderBehaviour playerEquipmentHolder = client.getComponent(PlayerEquipmentHolderBehaviour.class);
            PlayerEquipment playerEquipment = playerEquipmentHolder.getPlayerEquipment();
            var oldWeapon = playerEquipment.getRightWeapon(slot);
            if(oldWeapon != null){
                oldWeapon.dispose(); // 释放原本武器实体
            }

            PlayerCharacterHolder characterHolder = client.getComponent(PlayerCharacterHolder.class);
            GameObject character = characterHolder.getCharacter();

            PlayerHolder playerHolder = client.getComponent(PlayerHolder.class);
            Player player = playerHolder.getPlayer();
            String playerId = player.getId();

            if(playerInventoryService.hasItem(playerId,  weaponId)){

                return weaponFactoryFacade.getWeaponInstance(weaponId, character)
                        // 设置完槽位后，保存到数据库
                        .doOnNext(weapon -> playerEquipment.setRightWeapon(slot, weapon))
                        .then();

            }else {
                return Mono.empty();
            }
        });
    }

    /**
     * 使用对应槽位的道具
     */
    @Override
    public Mono<Void> useProp(Entity client, int slot){
        PlayerEquipmentHolderBehaviour playerEquipmentHolder = client.getComponent(PlayerEquipmentHolderBehaviour.class);
        PlayerEquipment playerEquipment = playerEquipmentHolder.getPlayerEquipment();
        var props = playerEquipment.getProps();
        Prop prop = props.get(slot);
        var propId = prop.getClassId(); // Prop的实体id 没有意义

        PlayerHolder playerHolder = client.getComponent(PlayerHolder.class);
        Player player = playerHolder.getPlayer();
        String playerId = player.getId();

        // 检查playerInventory 库存
        if(playerInventoryService.hasProp(playerId,  propId)){
            prop.use();
            return playerInventoryService.decreaseProp(playerId, propId);
        }

        return Mono.empty();
    }

    /**
     * 设置道具槽位
     */
    @Override
    public Mono<Void> setPropSlot(Entity client, int slot, String propId){
        return Mono.defer(()->{
            PlayerEquipmentHolderBehaviour playerEquipmentHolder = client.getComponent(PlayerEquipmentHolderBehaviour.class);
            PlayerEquipment playerEquipment = playerEquipmentHolder.getPlayerEquipment();
            Prop oldProp = playerEquipment.getProp(slot);
            if(oldProp != null){
                oldProp.dispose(); // 释放原本道具实体
            }

            PlayerCharacterHolder characterHolder = client.getComponent(PlayerCharacterHolder.class);
            GameObject character = characterHolder.getCharacter();

            PlayerHolder playerHolder = client.getComponent(PlayerHolder.class);
            Player player = playerHolder.getPlayer();
            String playerId = player.getId();

            if(playerInventoryService.hasProp(playerId,  propId)){
                return propFactoryFacade.getProp(propId, character)
                        .doOnNext(prop-> playerEquipment.setProp(slot, prop)).then();

            }else {
                return Mono.empty();
            }
        });
    }

    @Override
    public Mono<Void> castMagic(Entity client, int slot) {
        return null;
    }

    @Override
    public Mono<Void> setMagicSlot(Entity client, int slot, String magicId) {
        return null;
    }
}
