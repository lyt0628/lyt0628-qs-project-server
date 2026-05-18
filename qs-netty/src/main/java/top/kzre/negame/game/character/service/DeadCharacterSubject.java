package top.kzre.negame.game.character.service;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import top.kzre.neframework.core.Entity;
import top.kzre.negame.abstraction.character.DeadEventBus;
import top.kzre.negame.abstraction.character.event.DeadEvent;
import top.kzre.negame.abstraction.entity.DeadEntityEventBus;
import top.kzre.negame.abstraction.player.PlayerSession;

import java.util.Optional;

/**
 * 角色死亡事件->实体死亡事件。
 * 中间需要业务过滤。
 * 比如，玩家角色不发送
 */
@Service
public class DeadCharacterSubject {
    private  final DeadEventBus deadEventBus;
    private final DeadEntityEventBus deadEntityEventBus;

    public DeadCharacterSubject(DeadEventBus deadEventBus, DeadEntityEventBus deadEntityEventBus) {
        this.deadEventBus = deadEventBus;
        this.deadEntityEventBus = deadEntityEventBus;
    }

    @PostConstruct
    public void init(){
//        deadEventBus.deadEvents()
//                .filter(deadEventContextEvent -> {
//                    Entity client = deadEventContextEvent.getContext();
//                    DeadEvent event = deadEventContextEvent.getEvent();
//                    String entityId = event.entityId();
//                    Optional<PlayerSession> component = client.findComponent(PlayerSession.class);
//                });
    }
}
