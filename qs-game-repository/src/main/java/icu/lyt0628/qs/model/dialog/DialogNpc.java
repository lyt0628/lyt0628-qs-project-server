package icu.lyt0628.qs.model.dialog;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;


/**
 * DialogNPC 表示对话特定的一个NPC配置，
 * 包含说话者的名称，以及其他的 ui 展示配置项目
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Document
public class DialogNpc {
    @Id
    private String id;

    private String displayName;

}
