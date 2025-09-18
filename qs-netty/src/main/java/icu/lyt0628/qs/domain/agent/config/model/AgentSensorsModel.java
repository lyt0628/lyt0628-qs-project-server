package icu.lyt0628.qs.domain.agent.config.model;

import icu.lyt0628.qs.domain.agent.sensor.SoundSensor;
import icu.lyt0628.qs.domain.agent.sensor.VisionSensor;
import lombok.Data;

@Data
public class AgentSensorsModel {
    private VisionSensor visionSensor;
    private SoundSensor soundSensor;
}
