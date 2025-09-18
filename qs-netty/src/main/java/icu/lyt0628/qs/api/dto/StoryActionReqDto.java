package icu.lyt0628.qs.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StoryActionReqDto {
    private StoryAction action;
    private String id;
    private String contextId;
}
