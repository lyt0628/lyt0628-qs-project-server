package icu.lyt0628.qs.config;

/**
 * 一个客户端连接的状态
 */
public enum ClientState {
    HasConnected, // 客户端已经连接到服务器，是状态机激动的默认状态，因为只有在玩家联机之后才会为其创建状态机
    HasLogin, //客户端已经登录
    Loading, // 玩家尝试进入大世界，所以尝试加载资源
    InWorld, //客户端连接已经处在大世界中
    Disconnected, //玩家离线
}
