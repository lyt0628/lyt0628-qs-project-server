package icu.lyt0628.qs.model.dialog;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document
public class DialogNode {
    @Id
    private String id;
    /**
     * 说话者的名字
     */
    private String speaker;
    /**
     * 对话的内容
     */
    private String content;
    /**
     * 玩家的可选选项
     */
    private List<DialogOption> options = new ArrayList<>(); // 容器类型都使用静态构造防止空指针异常

    private List<String> adjacentNodeIds = new ArrayList<>();
    private List<OptionGuard> optionGuards = new ArrayList<>();

    @Transient
    private transient List<DialogNode> adjacentNodes = new ArrayList<>();
}
