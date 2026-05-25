package icu.lyt0628.qs.model.entity;

import icu.lyt0628.qs.model.math.Quaternion;
import icu.lyt0628.qs.model.math.Vector3;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;

/**
 * 游戏世界的一个实体，实体表示需要跨服务器和客户端关注的一个 对象
 * 玩家，玩家角色，monster，npc，还是地形，掉落物品...
 * <p>
 * 一个完整的 运行时实体由两个阶段产生
 * 先是 prefab， 组织基本的结构，装备行为组件
 * 然后通过 EntityFactory， 查询数据 或者是装备一些复杂构建的组件
 * <p>
 * 属性 prefab 用来指示 预制体
 * 属性 tag 用来指示 实体工厂
 * <p>
 * MongoDB 的数据大多的操作是只属于单个玩家，就记录而言并发的概率很低
 * 大部分数据都是开发时候录入，运行时候只读，也比较安全
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class Entity {
    /**
     * 实体记录id，代表一份实体的配置 entityRid
     * 同一实体的不同配置中，除了 type 和 prefab 以外的数据都是可变的。
     * 如果该实体是玩家角色， id就为玩家的 uid
     */
    @Id
    private String id;

    /**
     * 实体id
     */
    private String entityId;
    /**
     * 实体类型，标记一类具体实体， 用来索引 实体工厂
     */
    private String type;


    /**
     * 实体预制体的资源路径, 既是服务器预制体id，也是客户端预制体id
     * 对于大部分id，我们都要求客户端和服务器一致
     */
    private String prefab;

    private Vector3 position;
    private Quaternion rotation;
}
