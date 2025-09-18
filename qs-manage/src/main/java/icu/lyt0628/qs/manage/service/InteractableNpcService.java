package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.interact.InteractableNpc;
import icu.lyt0628.qs.model.interact.Interaction;
import reactor.core.publisher.Mono;

/**
 * 可交互Npc 实体
 */
public interface InteractableNpcService {
    Mono<InteractableNpc> createInteractableNpc(InteractableNpc npc);
    Mono<InteractableNpc> addInteractionAtLast(String id, Interaction interaction);
    Mono<InteractableNpc> addInteractionAtFirst(String id, Interaction interaction);
    Mono<InteractableNpc> addInteractionAfter(String id, String preId, Interaction interaction);
    Mono<InteractableNpc> addInteractionBefore(String id, String sucId, Interaction interaction);

}
