package top.kzre.negame.gateway.config;

/**
 * 一个客户端连接的状态
 */
public enum ClientState {
    HAS_CONNECTED, // 客户端已经连接到服务器，是状态机激动的默认状态，因为只有在玩家联机之后才会为其创建状态机
    HAS_LOGIN, //客户端已经登录
    LOADING_WORLD, // 玩家尝试进入大世界，所以尝试加载资源
    IN_WORLD, //客户端连接已经处在大世界中
    DISCONNECTED, //玩家离线
}
