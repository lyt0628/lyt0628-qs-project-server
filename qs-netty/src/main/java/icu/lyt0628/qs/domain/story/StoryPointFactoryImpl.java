package icu.lyt0628.qs.domain.story;

import icu.lyt0628.qs.model.story.UntilPositionStoryPoint;
import icu.lyt0628.qs.service.StoryPointService;
import icu.lyt0628.qs.system.StorySystem2;
import icu.lyt0628.qs.util.ModelUtils;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class StoryPointFactoryImpl implements StoryPointFactory{
    // 无状态的故事点，直接获取单例
//    private final DefaultStoryPoint defaultStoryPoint = new DefaultStoryPoint();
//    private final PerformanceStoryPoint performanceStoryPoint = new PerformanceStoryPoint();

    private final StoryPointService storyPointService;
    private final StorySystem2 storySystem2;

    public StoryPointFactoryImpl(StoryPointService storyPointService,
                                 StorySystem2 storySystem2) {
        this.storyPointService = storyPointService;
        this.storySystem2 = storySystem2;
    }

    @Override
    public Mono<StoryPoint> getStoryPoint(String storyPointId) {
        return storyPointService.getById(storyPointId)
                .map(storyPoint -> {
                    switch (storyPoint){
                        case UntilPositionStoryPoint untilPositionStoryPoint->{
                            return new icu.lyt0628.qs.domain.story.UntilPositionStoryPoint(storyPoint.getInitTransforms(), storyPoint.getFinalTransforms(), storyPoint.getControlEntities(), storySystem2,
                                    ModelUtils.convert(untilPositionStoryPoint.getPos()), untilPositionStoryPoint.getDistance());
                        }
                        default -> {
                            return new DefaultStoryPoint(storyPoint.getInitTransforms(), storyPoint.getFinalTransforms(), storyPoint.getControlEntities(), storySystem2);
                        }}
                });
    }
}
