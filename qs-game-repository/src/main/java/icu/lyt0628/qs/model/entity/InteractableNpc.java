package icu.lyt0628.qs.model.entity;

import icu.lyt0628.qs.model.interact.Interaction;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

/**
 * 可交互 Npc 的配置
 * 如何把故事线和交互 Npc 数据关联起来呢
 * 对于对话/对话表演交互形式，应该是可加的，表现为多个入口的对话 id，表现为对话的 trigger 形成的列表作为 入口
 * (gameStory, Chapter, Event, StoryPoint)
 * 这里的 interactNPC 目标用于故事线强绑定的 实体，
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Document
public class InteractableNpc extends EntityComponent {
    private String characterId;
    /**
     * 交互责任链， 由低指向高
     */
    private List<Interaction> interactions = new ArrayList<>();
}
