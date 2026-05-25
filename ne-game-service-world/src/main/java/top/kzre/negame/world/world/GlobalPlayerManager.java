package top.kzre.negame.world.world;

import org.luaj.vm2.ast.Str;

import java.util.Optional;

/**
 * 全局的玩家管理器，
 * 维护本服玩家的全局数据
 */
public interface GlobalPlayerManager {
    void bindWorld(String playerId, String worldId);

    void unbindWorld(String playerId);

    /**
     * 获取玩家所在的世界id
     */
    Optional<String> getPlayerWorldId(String playerId);

    /**
     * 玩家是否在本服务器中
     */
    boolean existsPlayer(String playerId);

    /**
     * 注册本服玩家id
     */
    void register(String playerId);

    void unregister(String playerId);
}
