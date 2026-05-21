package top.kzre.negame.auth.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

@Data
@AllArgsConstructor
@Table("player")  // 数据库表名
public class Player {
    @Id
    private String id;
    private String username;
    private String nickname;
    private String passwordHash;
    private Instant createdAt;
    private Instant updatedAt;
}