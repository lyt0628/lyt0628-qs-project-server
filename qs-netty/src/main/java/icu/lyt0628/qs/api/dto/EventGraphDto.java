package icu.lyt0628.qs.api.dto;

import icu.lyt0628.qs.model.util.Pair;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collection;

// 事件图现在只是作为 dto 存在
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventGraphDto {
    private String id;
    private String root;
    private Collection<Pair<String, String>> edges;
}