package top.kzre.negame.world.world;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DefaultGlobalPlayerManager implements GlobalPlayerManager {

    /**
     * 在线玩家状态： playerId -> 玩家所属世界条目
     * world 为 null 表示在线但尚未进入任何世界
     */
    private final ConcurrentHashMap<String, PlayerEntry> playerWorldMap = new ConcurrentHashMap<>();

    @Override
    public void register(String playerId) {
        if (playerId != null) {
            playerWorldMap.putIfAbsent(playerId, new PlayerEntry(null));
        }
    }

    @Override
    public void unregister(String playerId) {
        if (playerId != null) {
            playerWorldMap.remove(playerId);
        }
    }

    @Override
    public void bindWorld(String playerId, String worldId) {
        if (playerId == null || worldId == null) {
            return;
        }
        // 仅对已注册的玩家有效，否则忽略（保证一致性）
        if (playerWorldMap.containsKey(playerId)) {
            playerWorldMap.put(playerId, new PlayerEntry(worldId));
        }
    }

    @Override
    public void unbindWorld(String playerId) {
        if (playerId != null) {
            // 保持在线状态，仅清除世界绑定，通过替换整个对象保证线程安全
            PlayerEntry current = playerWorldMap.get(playerId);
            if (current != null) {
                playerWorldMap.put(playerId, new PlayerEntry(null));
            }
        }
    }

    @Override
    public Optional<String> getPlayerWorldId(String playerId) {
        if (playerId == null) {
            return Optional.empty();
        }
        PlayerEntry entry = playerWorldMap.get(playerId);
        return Optional.ofNullable(entry).map(PlayerEntry::getWorld);
    }

    @Override
    public boolean existsPlayer(String playerId) {
        return playerId != null && playerWorldMap.containsKey(playerId);
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @ToString
    private static class PlayerEntry {
        private String world;
    }
}