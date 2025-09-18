package icu.lyt0628.qs.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlayerStoryContextDto {
    private String currentAct;
    private String currentChapter;
    private List<String> activeEvents = new ArrayList<>();
}
