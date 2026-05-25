package icu.lyt0628.qs.model.quest;


import icu.lyt0628.qs.model.reward.Reward;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Document
public class Quest {
    @Id
    private String id;

    /**
     * 任务分类：主线、支线、日常
     */
    private QuestCategory category;

    /**
     * 前置任务 ID 列表，用于解锁条件
     */
    private List<String> prerequisiteQuestIds = new ArrayList<>();

    /**
     * 任务奖励列表
     */
    private List<Reward> rewards = new ArrayList<>();

    /**
     * 事件驱动的任务目标映射。
     * Key: 事件唯一标识
     * Value: 当该事件触发后，任务展示的目标集合。
     * 任务生命周期的不同阶段对应不同事件，从而切换目标。
     */
    private Map<String, List<QuestObjective>> eventObjectives = new HashMap<>();


}
