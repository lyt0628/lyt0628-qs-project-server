package icu.lyt0628.qs.domain.player;

import icu.lyt0628.qs.common.ecs.ComponentBase;
import icu.lyt0628.qs.domain.GameEntity;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;

@Component
public class PlayerComp extends ComponentBase
    implements Player{

    @Getter
    @Setter
    private String playerId;

    @Getter
    @Setter
    private GameEntity activeCharacter;

}
