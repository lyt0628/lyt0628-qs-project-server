package icu.lyt0628.qs.system;

import icu.lyt0628.qs.common.ecs.Entity;
import reactor.core.publisher.Mono;

/**
 * 故事线控制系统
 * 与组件完全绑定的就叫做系统，无状态的称为服务
 * 数据和行为强绑定的也称为服务
 *
 * 负责管理运行时的事件状态，以及处理事件，章节，幕，的发展事件
 */
public interface StorySystem {
    long getUpdateTimestamp(Entity client);


    // 发展故事线

    /**
     * 故事线DAG 在客户端维护，所以 id 由外部提供.
     * 现阶段，服务器的行为就是，直接修改数据库或运行时进度，然后返回结果.
     *
     */
    Mono<Void> entryStoryPoint(Entity client, String eventId,String storyPointId);
    Mono<Void> exitStoryPoint(Entity client, String eventId, String storyPointId);
    Mono<Void> entryEvent(Entity client, String eventId);
    Mono<Void> completeEvent(Entity client, String storyPointId);
    Mono<Void> entryChapter(Entity client, String chapterId);
    Mono<Void> completeChapter(Entity client, String chapterId);
    Mono<Void> entryAct(Entity client, String actId);
    Mono<Void> completeAct(Entity client, String actId);
    Mono<Void> entryStory(Entity client, String storyId);
    Mono<Void> completeStory(Entity client, String storyId);


}
