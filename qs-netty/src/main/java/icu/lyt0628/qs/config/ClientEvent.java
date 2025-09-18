package icu.lyt0628.qs.config;


public enum ClientEvent {
//    Extended Events
    Connect,
    Login, //玩家完成登录
    TryEnterWorld, // 玩家尝试进入大世界
    EnterWorldSuccess, // 玩家成功进入大世界，资源加载什么的都没有问题
    ExitWorld, //玩家从大世界中离开
    Logout, // 玩家登出帐号
    Disconnect, // 玩家离线


//    Internal Events Of InWorld State
    Move, // 玩家移动事件，驱动场景更新， 更新频率不用太快, 0.5s
}
