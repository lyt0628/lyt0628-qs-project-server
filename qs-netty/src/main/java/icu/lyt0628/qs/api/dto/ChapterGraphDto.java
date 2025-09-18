package icu.lyt0628.qs.api.dto;

import icu.lyt0628.qs.model.util.Pair;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collection;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChapterGraphDto {
    private String id;
    private String root;
    private Collection<Pair<String, String>> edges;
}
