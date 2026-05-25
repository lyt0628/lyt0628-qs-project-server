package top.kzre.negame.world.event;


import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import top.kzre.negame.world.world.GlobalPlayerManager;

@Component
public class PlayerEventHandler {

    private final GlobalPlayerManager globalPlayerManager;

    public PlayerEventHandler(GlobalPlayerManager globalPlayerManager) {
        this.globalPlayerManager = globalPlayerManager;
    }


    @EventListener
    public void onPlayerEnterWorld(PlayerEnterWorldEvent event) {
        String playerId = event.getPlayerId();
        String worldId = event.getWorldId();

        globalPlayerManager.register(playerId); // 确保玩家上线
        globalPlayerManager.bindWorld(playerId, worldId); // 注册玩家所在大世界
    }

    @EventListener
    public void onPlayerLeaveWorld(PlayerLeaveWorldEvent event) {
        String playerId = event.getPlayerId();
        globalPlayerManager.unbindWorld(playerId);
    }
}
