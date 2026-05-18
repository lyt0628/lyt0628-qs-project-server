package icu.lyt0628.qs.model.player;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 玩家故事，幕进度状态
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document
public class PlayerActState {

    @Id
    private String id;

    private String playerId;

    private String actId;
    private boolean completed;
}
