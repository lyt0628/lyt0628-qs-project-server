package icu.lyt0628.qs.core.client.loadworld;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class DefaultLoadWorldTaskResult implements LoadWorldTaskResult{
    private String message;
    private LoadWorldTaskResultType result;
}
