package icu.lyt0628.qs.model.performance;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 虚拟对话表演的数据
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DialogPerformance extends Performance {

    private String dialogId;

    @Override
    public PerformanceType getType() {
        return PerformanceType.DIALOG;
    }
}
