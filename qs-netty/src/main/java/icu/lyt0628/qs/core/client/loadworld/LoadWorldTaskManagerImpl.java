package icu.lyt0628.qs.core.client.loadworld;

import icu.lyt0628.qs.api.builder.LoadWorldMessageStreamBuilder;
import icu.lyt0628.qs.api.dto.LoadWorldProgressRespDto;
import icu.lyt0628.qs.api.dto.LoadWorldState;
import icu.lyt0628.qs.api.stream.StreamSubscription;
import icu.lyt0628.qs.api.stream.SubscriptionManager;
import top.kzre.negame.config.ClientEvent;
import top.kzre.negame.config.ClientState;
import icu.lyt0628.qs.core.ComponentBase;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Scope;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * Client组件，维护进入大世界的一个任务集合，
 * 当所有任务完成的时候，向客户端发送服务器初始化完成消息
 *
 * 表示一个消息序列的形式，基本上无状态，在每次进入大世界完成时
 * 一系列消息交互。
 * 只是功能实体，不过作为组件提供罢了
 *
 * TODO 大世界初始化是固定流程，不应该注册什么的，硬编码写作方法就好
 */
@Slf4j
@Component
@Scope("prototype")
public class LoadWorldTaskManagerImpl
        extends ComponentBase implements LoadWorldTaskManager {
    private final ConcurrentLinkedDeque<LoadWorldTask> tasks = new ConcurrentLinkedDeque<>();
    private final LoadWorldMessageStreamBuilder loadWorldMessageStreamBuilder;

    private StreamSubscription loadWorldSubscription;
    private Sinks.Many<LoadWorldProgressRespDto> loadWorldRespSink;
    public LoadWorldTaskManagerImpl(LoadWorldMessageStreamBuilder loadWorldMessageStreamBuilder) {
        this.loadWorldMessageStreamBuilder = loadWorldMessageStreamBuilder;

    }

    @Override
    public void onStart() {

        getEntity().getComponentReactively(SubscriptionManager.class)
               .doOnNext(m->{
                   var holder = loadWorldMessageStreamBuilder.build();
                   loadWorldRespSink = holder.respSink();
                   loadWorldSubscription = holder.subscription();
                   m.register(loadWorldSubscription);
               }).subscribe();
    }

    @Override
    public Mono<Void> initializeWorld() {
        return Flux.fromIterable(tasks)
                .flatMap(LoadWorldTask::onEnterWorld)
                .map(result->{
                    if(result.getResult() == LoadWorldTaskResultType.SUCCESS){
                        return result.getMessage();
                    }else {
                        log.warn("load world task fault!");
                        return "fault";
                    }
                })
                .doOnNext(msg->{
                    if(loadWorldRespSink != null){
                        loadWorldRespSink.tryEmitNext(new LoadWorldProgressRespDto(
                                msg, 0.5f, LoadWorldState.IN_PROGRESS
                        ));
                    }
                })
                .doOnComplete(()->{
                    loadWorldRespSink.tryEmitNext(new LoadWorldProgressRespDto(
                            "ok", 1f, LoadWorldState.SUCCESS
                    ));
                    top.kzre.negame.util.GameStateMachineHolder stateMachineHolder = getEntity().requireComponent(top.kzre.negame.util.GameStateMachineHolder.class);
                    StateMachine<ClientState, ClientEvent> stateMachine = stateMachineHolder.getStateMachine();
                    // 切换服务器大世界状态
                    stateMachine.sendEvent(Mono.just(MessageBuilder
                                    .withPayload(ClientEvent.ENTER_WORLD_SUCCESS).build()))
                            .subscribe();
                })
                .then();
    }

    @Override
    public void registerTask(LoadWorldTask task) {
        if(task != null){
            tasks.add(task);
        }
    }

    @Override
    public void unregisterTask(LoadWorldTask task) {
        if(task != null){
            tasks.remove(task);
        }
    }

}
