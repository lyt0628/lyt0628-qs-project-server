package top.kzre.negame.world.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class PlayerRttInfo {
    private float smoothedRttMs;
    private float rttVarianceMs;
    private float minRttMs = Float.MAX_VALUE;
    private float maxRttMs;
    private float averageRttMs;
    private float lossRate;
    private int timeoutCount;
    private int updateCount;
    private long lastUpdateTimestamp;

}
