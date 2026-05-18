package icu.lyt0628.qs.core.service;

import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;

/**
 * 客户端生命周期控制系统
 *
 * 1. 需要先对服务器重构
 * 2. 完成合适的资源管理路径
 * TODO 把一些应用层服务逻辑迁移到 ddd 服务中
 */
public interface ClientLifecycleService {
    /**
     * 启动各个模块，作为 client 的组件提供服务。
     * 一般是客户端特定的资源，
     * 比如 Lua 环境
     * 这些资源 在 quitGame 时候关闭
     */
    Mono<Void> startModules(Entity client);
//    Mono<Boolean> login(Entity client, String uid, String pwd);

    Mono<Boolean> login(Entity client, String uid, String pwd);

    /**
     * 玩家进入大世界
     */
    Mono<Void> enterWorld(Entity client);
    /**
     * 玩家退出大世界
     */
    Mono<Void> exitWorld(Entity client);

    /**
     * 停止游戏，执行完之后，服务器就不再持有任何关于这个客户端的状态
     * 当Entity被 GC 回收之后应该完全恢复
     *
     * 如果被迫断开，就在 Netty 回调中调用这个函数的变体quitGameForce,
     * 只保存服务器状态，完全丢弃客户端状态
     */
    Mono<Void> quitGame(Entity client);
}
