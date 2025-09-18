package icu.lyt0628.qs.domain.story;

import icu.lyt0628.qs.constant.Messages;
import icu.lyt0628.qs.model.math.Transform;
import icu.lyt0628.qs.system.StorySystem2;
import icu.lyt0628.qs.util.Disposable;
import icu.lyt0628.qs.util.messager.Messager;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

/**
 * 直到某个怪物被击败的故事点
 * 启动时候监听击败消息。
 * 结束时候检测是否收到消息。
 */
public class UntilDefeatStoryPoint extends AbstractStoryPoint {
    /**
     * 需要击败的目标实体
     */
    private final List<String> targetIds;
    private final Messager messager;
    private Disposable disposable;

    public UntilDefeatStoryPoint(List<String> targetIds, Messager messager, Map<String, Transform> initTransform, Map<String, Transform> finalTransform, List<String> controlEntities, StorySystem2 storySystem2) {
        super(initTransform, finalTransform, controlEntities, storySystem2);
        this.targetIds = targetIds;
        this.messager = messager;
    }

    /**
     * 进入事件后开始监听消息
     */
    @Override
    public Mono<Void> entry(StoryPointContext context) {
        // TODO 既然采用实例的方式，就放弃 context 参数
        // 监听消息

        return super.entry(context)
                .then(Mono.fromRunnable(()->{
                    disposable = messager.<String, String>addListener(Messages.MESSAGE_COMBATER_DIE, (targetId, killerId)->{
                        targetIds.remove(targetId);
                    });
        }));
    }

    @Override
    public Mono<Boolean> verifyComplete(StoryPointContext context) {
        // 验证击败
        return super.exit(context)
                .then(Mono.defer(()->{
                    var b = targetIds.isEmpty();
                    if(b){
                        disposable.dispose();
                    }
                    return Mono.just(b);
                }));
    }



}