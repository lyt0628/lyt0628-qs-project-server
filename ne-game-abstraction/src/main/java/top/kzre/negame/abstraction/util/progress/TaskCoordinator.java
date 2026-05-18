package top.kzre.negame.abstraction.util.progress;

import reactor.core.publisher.Flux;

public interface TaskCoordinator {
    void addTask(Task task);

    Flux<ProgressEvent> start();

    int getConcurrency();

    void setConcurrency(int concurrency);
}
