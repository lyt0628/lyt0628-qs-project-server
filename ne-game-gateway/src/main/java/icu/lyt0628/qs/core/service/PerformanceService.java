package icu.lyt0628.qs.core.service;

import icu.lyt0628.qs.model.performance.Performance;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Cine 表演的查询服务.
 */
@Deprecated
public interface PerformanceService {
    /**
     * 获得浅层次的表演信息，也就是只有根节点的表演数据
     */
    Mono<Performance> getPerformanceShallow(String id);

    /**
     * 根据表演树的根表演获取整个表演树， 表演树的所有节点平铺成一个流
     */
    Flux<Performance> getPerformanceTree(String perfId);
}
