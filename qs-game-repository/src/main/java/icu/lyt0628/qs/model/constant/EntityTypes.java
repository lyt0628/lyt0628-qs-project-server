package icu.lyt0628.qs.model.constant;

public final class EntityTypes {
    public final static String GENERIC_CHARACTER_AGENT = "GENERIC_CHARACTER_AGENT";
    public final static String AGENT_CHARACTER = "AGENT_CHARACTER";
    public final static String PLAYER_CHARACTER = "PLAYER_CHARACTER";
    public final static String INTERACTABLE_NPC = "INTERACTABLE_NPC";
    public final static String PICKABLE_ITEM = "PICKABLE_ITEM";

    @Deprecated
    public final static String GENERIC_CHARACTER = "GENERIC_CHARACTER";
    /**
     * Samurai 游戏ai， 这种完全可以使用 预制体进行的实体，请直接使用预制体完成，
     * 由于客户端数据需要从服务器请求获得，所以客户端基本上不可能只用预制体构建，
     * 但服务器由于自身是完备的，完全可以全称用预制体简化构建
     */
    @Deprecated
    public final static String AGENT_SAMURAI = "AGENT_SAMURAI";
    @Deprecated
    public final static String PREFAB = "PREFAB";
    @Deprecated
    public final static String DEFAULT = "DEFAULT";
}
