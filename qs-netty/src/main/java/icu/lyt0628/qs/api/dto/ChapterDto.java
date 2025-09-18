package icu.lyt0628.qs.api.dto;

import icu.lyt0628.qs.model.util.Pair;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChapterDto {
    private String root;
    private List<Pair<String, String>> edges;
}