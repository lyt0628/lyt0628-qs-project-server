package top.kzre.negame.abstraction.player.event;

import top.kzre.negame.abstraction.player.Player;

public record PlayerSessionEvent(Player player,
                                 EventType type,
                                 LogoutReason logoutReason) {

    // 紧凑构造器：对登录事件要求 player 非空，且登出事件不允许携带无意义的 logoutReason
    public PlayerSessionEvent {
        if (type == EventType.LOGIN) {
            if (player == null) throw new IllegalArgumentException("Login event must have a player");
        }
        // 登出事件的 logoutReason 可以为 null（如果未指定原因），但通常应提供
    }

    /**
     * 创建登录事件
     */
    public static PlayerSessionEvent login(Player player) {
        return new PlayerSessionEvent(player, EventType.LOGIN, null);
    }

    /**
     * 创建登出事件（携带原因）
     */
    public static PlayerSessionEvent logout(Player player, LogoutReason reason) {
        return new PlayerSessionEvent(player, EventType.LOGOUT, reason);
    }

    /**
     * 创建登出事件（默认主动登出，无玩家引用）
     */
    public static PlayerSessionEvent logout() {
        return new PlayerSessionEvent(null, EventType.LOGOUT, LogoutReason.LOGOUT);
    }

    public static PlayerSessionEvent logout(Player player) {
        return new PlayerSessionEvent(player, EventType.LOGOUT, LogoutReason.LOGOUT);
    }

    public enum EventType {
        LOGIN,
        LOGOUT
    }

    public enum LogoutReason {
        UNKNOWN,
        /**
         * 主动登出
         */
        LOGOUT,
        /**
         * 连接断开
         */
        DISCONNECT,
        /**
         * 会话超时
         */
        TIMEOUT
    }
}