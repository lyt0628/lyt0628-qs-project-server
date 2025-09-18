package icu.lyt0628.qs.constant;

public final class EntityTypes {
    public final static String GENERIC_CHARACTER = "GENERIC_CHARACTER";
    /**
     * 交互Npc， 以单纯请求响应完成任务
     */
    public final static String INTERACTABLE_NPC = "INTERACTABLE_NPC";
    /**
     * 玩家角色
     */
    public final static String PLAYER_CHARACTER = "PLAYER_CHARACTER";
    /**
     * Samurai 游戏ai， 这种完全可以使用 预制体进行的实体，请直接使用预制体完成，
     * 由于客户端数据需要从服务器请求获得，所以客户端基本上不可能只用预制体构建，
     * 但服务器由于自身是完备的，完全可以全称用预制体简化构建
     */
    public final static String AGENT_SAMURAI = "AGENT_SAMURAI";
    public final static String PREFAB = "PREFAB";
    public final static String DEFAULT = "DEFAULT";
}
