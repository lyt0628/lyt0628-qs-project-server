package icu.lyt0628.qs.client.player;

import icu.lyt0628.qs.common.ecs.ComponentBase;
import icu.lyt0628.qs.model.player.Player;
import lombok.Getter;
import lombok.Setter;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * 一个客户端一个玩家，因此作为 ComponentBase 实现
 */
@Setter
@Getter
@Component
@Scope("prototype")
public class PlayerHolder extends ComponentBase {
    /// 运行时候维护玩家帐号数据的组件，
    private Player player;
}
