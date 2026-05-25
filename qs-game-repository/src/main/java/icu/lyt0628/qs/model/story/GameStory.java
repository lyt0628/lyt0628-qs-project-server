package icu.lyt0628.qs.model.story;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.apache.logging.log4j.util.Strings;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

/**
 * 引用章节的容器， 视情况可能用来组织
 * 主线故事，长期支线，DLC 故事线 之类的东西
 */
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Data
@Document
public class GameStory extends PersistStoryLayer {
    @Id
    private String id;

    private List<String> actIds = new ArrayList<>();

    @Transient
    private transient List<Act> acts = new ArrayList<>();

    public void addAct(Act act) {
        if (Strings.isBlank(act.getId())) {
            throw new IllegalArgumentException("act id cannot be blank");
        }

        actIds.add(act.getId());
        acts.add(act);
    }
}
