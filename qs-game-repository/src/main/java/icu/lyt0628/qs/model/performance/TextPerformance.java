package icu.lyt0628.qs.model.performance;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TextPerformance extends Performance {
    private String text;

    @Override
    public PerformanceType getType() {
        return PerformanceType.TEXT;
    }
}
