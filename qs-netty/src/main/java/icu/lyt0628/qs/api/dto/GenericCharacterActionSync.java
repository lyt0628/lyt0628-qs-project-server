package icu.lyt0628.qs.api.dto;

import icu.lyt0628.qs.api.builder.GenericCharacterMoveCommandData;
import lombok.Data;

@Data
public class GenericCharacterActionSync {
    private GenericCharacterControllerAction type;
    private GenericCharacterMoveCommandData moveCommandData;
    private boolean isDead;
}
