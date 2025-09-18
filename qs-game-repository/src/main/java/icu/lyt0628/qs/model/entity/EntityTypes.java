package icu.lyt0628.qs.model.entity;

/**
 * 这里的 EntityTag 是一般领域的 标记，
 * 不包括玩家那种由特殊领域产生的实体，那种实体由运行时领域产生而不是记录到
 * 通用存储中.
 */
public class EntityTypes {
    public final static String GENERIC_CHARACTER = "GENERIC_CHARACTER";
    public final static String INTERACTABLE_NPC = "INTERACTABLE_NPC";
    /**
     * 仅仅应用预制体，不做任何初始化的实体
     */
    public final static String DEFAULT = "DEFAULT";
}