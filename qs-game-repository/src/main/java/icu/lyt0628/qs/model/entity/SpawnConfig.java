package icu.lyt0628.qs.model.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Data
@Document
public class SpawnConfig {
    @Id
    private String id;                // 配置文档ID
    private String zoneId;            // 区域标识（用于匹配默认配置）
    private List<SpawnEntry> spawnEntries = new ArrayList<>();
    private List<SpawnEntry> despawnEntries = new ArrayList<>();
}
