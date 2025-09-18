package icu.lyt0628.qs.api.dto;

import icu.lyt0628.qs.model.UiItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlayerInventoryRespDto {
    private List<UiItem> items = new ArrayList<>();
}
