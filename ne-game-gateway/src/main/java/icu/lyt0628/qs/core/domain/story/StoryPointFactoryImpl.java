package icu.lyt0628.qs.core.domain.story;

import icu.lyt0628.qs.core.service.story.StoryPointService;
import icu.lyt0628.qs.model.story.UntilPositionStoryPoint;
import icu.lyt0628.qs.util.ModelUtils;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class StoryPointFactoryImpl implements StoryPointFactory {
    // 无状态的故事点，直接获取单例
//    private final DefaultStoryPoint defaultStoryPoint = new DefaultStoryPoint();
//    private final PerformanceStoryPoint performanceStoryPoint = new PerformanceStoryPoint();

    private final StoryPointService storyPointService;

    public StoryPointFactoryImpl(StoryPointService storyPointService) {
        this.storyPointService = storyPointService;

    }

    @Override
    public Mono<StoryPoint> getStoryPoint(String storyPointId) {
        return storyPointService.getById(storyPointId)
                .map(storyPoint -> {
                    switch (storyPoint) {
                        case UntilPositionStoryPoint untilPositionStoryPoint -> {
                            return new icu.lyt0628.qs.core.domain.story.UntilPositionStoryPoint(storyPoint.getInitTransforms(), storyPoint.getFinalTransforms(), storyPoint.getControlEntities(),
                                    ModelUtils.convert(untilPositionStoryPoint.getPos()), untilPositionStoryPoint.getDistance());
                        }
                        default -> {
                            return new DefaultStoryPoint(storyPoint.getInitTransforms(), storyPoint.getFinalTransforms(), storyPoint.getControlEntities());
                        }
                    }
                });
    }
}
