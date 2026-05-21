package top.kzre.negame.gateway.config;

public enum ClientEvent {
    HAS_CONNECTED,        // 客户端成功连接到服务器
    HAS_LOGIN,            // 玩家登录验证成功
    TRY_ENTER_WORLD,      // 玩家请求进入大世界
    ENTER_WORLD_SUCCESS,  // 资源加载完毕，成功进入大世界
    TRY_EXIT_WORLD,       // 玩家请求离开大世界
    LOGOUT,               // 玩家主动登出
    DISCONNECT,           // 玩家离线（连接断开）
}