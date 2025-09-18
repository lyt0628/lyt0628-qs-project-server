package icu.lyt0628.qs.model.constant;

public class Constants {
    /**
     * 主线故事的故事id
     */
    public static final String MAIN_STORY_ID = "main";
    /**
     * 玩家角色的实体 id，设置为这个固定值
     */
    public static final String PLAYER_ENTITY_ID = "player";
    // 其它的固定实体的id,这些实体是具名的存在，在甲处出现就不该在乙处出现
    // 如果想要连续的故事点中执行despawn再spawn，就设置成不同的实体
    public static final String ENTITY_SHAISTA_ID = "shaista";
    public static final String DEFAULT_PREFAB_ID = "default";


    public static final String PLAYER_ID_LYT0628 = "lyt0628";



    /**
     * 完成哨兵，当目标为哨兵的时候表示完成.
     */
    public static final String END = "END";
    /**
     * 最新哨兵，当目标为该哨兵的时候，表示状态位于最新，尝试获取更新的状态.
     */
    public static final String LATEST = "LATEST";
}
