package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.player.DialogChoice;
import icu.lyt0628.qs.model.player.DialogState;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class PlayerDialogServiceImpl
    implements PlayerDialogService{

    @Override
    public Mono<DialogChoice> getChoice(String playerId, String nodeId) {
        return null;
    }

    @Override
    public Mono<DialogState> getDialogState(String playerId, String dialogId) {
        return null;
    }
}
