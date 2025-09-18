package icu.lyt0628.qs.model.performance.verifer;

import icu.lyt0628.qs.model.performance.Performance;
import reactor.core.publisher.Mono;

/**
 * 表演数据完整性的验证器，
 */
public interface PerformanceVerifier {
    Mono<Performance> verify(Performance performance);
}
