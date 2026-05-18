package top.kzre.negame.abstraction.player;

import reactor.core.publisher.Flux;
import top.kzre.negame.abstraction.player.intent.MoveIntent;

public interface PlayerIntentSource {
    Flux<MoveIntent> moveIntents();
}
