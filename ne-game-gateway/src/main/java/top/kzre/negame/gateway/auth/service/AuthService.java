package top.kzre.negame.gateway.auth.service;

import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;

/**
 * 客户端生命周期控制系统
 * <p>
 * 1. 需要先对服务器重构
 * 2. 完成合适的资源管理路径
 * TODO 把一些应用层服务逻辑迁移到 ddd 服务中
 */
public interface AuthService {

    Mono<Boolean> login(Entity client, String uid, String pwd);

}
