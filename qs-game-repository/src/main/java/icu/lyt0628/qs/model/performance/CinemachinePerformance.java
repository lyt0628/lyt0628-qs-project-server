package icu.lyt0628.qs.model.performance;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CinemachinePerformance extends Performance {
    private List<EntityBinding> entityBindings = new ArrayList<>();
    private List<ContextBinding> contextBindings = new ArrayList<>();
    // 其他需要绑定的对象，都以对上面绑定引用的形式获取
    private String follow;
    private String lookAt;
    private float duration;
    // 需要用到多个虚拟相机的话另外设置表演
    private String virtualCamera;

    @Override
    public PerformanceType getType() {
        return PerformanceType.CINEMACHINE;
    }
}
