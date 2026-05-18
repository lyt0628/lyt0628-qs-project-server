package top.kzre.negame.abstraction.util.progress;


import org.reactivestreams.Publisher;
import reactor.core.publisher.Flux;


import java.time.Instant;
import java.util.function.Supplier;

/**
 * 进度任务
 *
 * @param taskId      任务id
 * @param displayName 任务名称,显示或debug 用
 * @param complex     复杂度，用来动态占比进度
 * @param retry       重试次数，如果出现任务失败尝试重试， 0 表示不可重试，或者无需重试
 * @param timeout     超时时间，对于非必须任务，超时就直接放弃，对于必须任务，会尽力重试
 * @param required    任务是否必须，如果必须，那么任务失败，就会终止整个进度。
 */
public record Task(
        String taskId,
        String displayName,
        int complex,
        boolean required,
        int retry,
        float timeout,
        Supplier<Flux<TaskProgress>> task
) {
}
