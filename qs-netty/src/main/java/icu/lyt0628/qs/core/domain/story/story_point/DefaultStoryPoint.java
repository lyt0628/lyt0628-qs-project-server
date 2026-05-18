package icu.lyt0628.qs.core.domain.story.story_point;


public class DefaultStoryPoint extends StoryPointModule {
    private StoryPointModel model;

    public DefaultStoryPoint(StoryPointModel model) {
        this.model = model;
    }

    // 很多东西都需要得到客户端的确认才行，得异步才行
    // 动态Spawn的内容由 故事点做
    @Override
    public void entry(StoryPointContext context) {

    }

    @Override
    public void exit(StoryPointContext context) {

    }
}