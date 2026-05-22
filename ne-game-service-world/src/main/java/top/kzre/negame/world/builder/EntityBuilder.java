package top.kzre.negame.world.builder;

import reactor.core.publisher.Mono;
import top.kzre.neframework.engine.GameObject;

/**
 * 实体构建器（异步）。
 * <p>
 * 所有实现类必须保证：
 * <ul>
 *   <li>返回的 Mono 最终会在<strong>世界主线程</strong>上完成，可通过
 *       {@code .publishOn(world.attr(WorldAttributes.WORLD_SCHEDULER_KEY).get())} 切换线程。</li>
 *   <li>创建并启动的 {@link GameObject} 应已添加必要的组件（包括 {@code Entity} 组件
 *       以便自动注册到 EntityManager）。</li>
 *   <li>不应阻塞世界更新循环；数据库查询等 I/O 应在异步线程中执行，然后切换回世界线程装配实体。</li>
 * </ul>
 */
public interface EntityBuilder {

    /**
     * 异步创建实体。
     *
     * @param context 实体创建所需的所有参数
     * @return 装配完毕并已启动的 GameObject 的 Mono
     */
    Mono<GameObject> createEntity(EntityContext context);
}