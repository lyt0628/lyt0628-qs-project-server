package icu.lyt0628.qs.core.service;

import icu.lyt0628.qs.model.performance.Performance;
import icu.lyt0628.qs.repo.PerformanceRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * 单集合储存继承结果不需要重建。
 * 海绵这里要做 z校验
 */
@Service
public class PerformanceServiceImpl implements PerformanceService {
    private final PerformanceRepo perfRepo;

    public PerformanceServiceImpl(PerformanceRepo perfRepo) {
        this.perfRepo = perfRepo;
    }

    @Override
    public Mono<Performance> getPerformanceShallow(String id) {
        return perfRepo.findById(id);
    }

    @Override
    public Flux<Performance> getPerformanceTree(String perfId) {

        return perfRepo.findById(perfId)
                // 获取 parentId 引用子级
                .expand(perf -> perfRepo.findAllByParentId(perf.getId()))
                // 获取 嵌套文档引用的子级(内部嵌套的子级不允许从外部设置子级，所以把这个flatmap放后面)
                .flatMap(perf -> Flux.concat(Mono.just(perf), Flux.fromIterable(perf.getChildren())));

    }
}
