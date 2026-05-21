package icu.lyt0628.qs.api.dto;


public class PlayerStoryProgressRespDto {
    /*
     * 章节Id， 当前开发不考虑章节层次
     */
//    private String chapterId;
    /**
     * 玩家进度是否抵达当前生产的故事的最终话
     */
    private boolean latest;
    /**
     * 我们现在暂且当故事是线性进展的
     */
    private String eventId;

    private String storyPointId;
//    StateMachineRuntimePersister
}
