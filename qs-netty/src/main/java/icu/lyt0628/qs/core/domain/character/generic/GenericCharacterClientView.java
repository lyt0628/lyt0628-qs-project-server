package icu.lyt0628.qs.core.domain.character.generic;

import icu.lyt0628.qs.api.dto.GenericCharacterViewAction;
import icu.lyt0628.qs.api.dto.GenericCharacterViewActionEventDto;
import icu.lyt0628.qs.api.event_ack.GameEventFacade;
import icu.lyt0628.qs.api.events.GenericCharacterViewActionEvent;
import icu.lyt0628.qs.core.domain.GameEntity;
import icu.lyt0628.qs.engine.GameObject;
import reactor.core.publisher.Mono;
import top.kzre.negame.util.ClientEntityUtils;

/**
 * 对于关键状态对客户端进行同步
 */
public class GenericCharacterClientView {
    private GenericCharacterModel model;
    private final ClientSyncGenericCharacterModelListener modelListener = new ClientSyncGenericCharacterModelListener();
    private final GameObject characterGo;
    private final String entityId;
//    private final GameEventFacade eventFacade;
    public GenericCharacterClientView(GenericCharacterModel model, GameObject characterGo) {
        this.characterGo = characterGo;
        GameEntity gameEntity = characterGo.requireComponent(GameEntity.class);
        this.entityId = gameEntity.getEntityId();
//        this.eventFacade = ClientEntityUtils.getEventFacade(characterGo);
        setModel(model);
    }

    public void setModel(GenericCharacterModel model){
        if(this.model != null){
            this.model.removeListener(modelListener);
        }
        this.model = model;
        if(this.model != null){
            model.addListener(modelListener);
        }
    }

    private void handleCharacterDie(){
        var data = new GenericCharacterViewActionEventDto();
        data.setEntityId(entityId);
        data.setAction(GenericCharacterViewAction.SET_DEAD);
        data.setDead(true);
        // TODO 死亡应该在限界上下文执行广播,不是这里
//        eventFacade.send(Mono.just(new GenericCharacterViewActionEvent(data))).subscribe();
    }

    private class ClientSyncGenericCharacterModelListener implements GenericCharacterModelListener{

        @Override
        public void onEvent(GenericCharacterModelEvent e, GenericCharacterModel model) {
            if(e == GenericCharacterModelEvent.CHARACTER_DIE){
                GenericCharacterClientView.this.handleCharacterDie();
            }
        }
    }
}
