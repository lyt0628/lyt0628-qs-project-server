package icu.lyt0628.qs.model.player;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

/**
 * 玩家账户模型（顶级数据，存储在 PostgreSQL 中保证严格一致性）。
 * 记录登录凭证和基础信息，不包括运行时状态（如在线状态、当前生命值等）。
 */
@Data
@AllArgsConstructor
@Table
public class Player {

    /**
     * 玩家唯一标识（通常由系统生成，如 UUID）。
     */
    @Id
    private String id;
    /**
     * 过渡阶段使用
     */
    @Deprecated
    private String username;
    /**
     * 显示昵称（可修改，不可为空）。
     */
    private String nickname;
    /**
     * 密码哈希（加密后的结果，不可为空）。
     */
    private String passwordHash;


    private Instant createdAt;
    private Instant updatedAt;
}