package icu.lyt0628.qs.core.system.generic_character;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class GenericCharacterActionResultImpl
        implements GenericCharacterActionResult {

    GenericCharacterActionResultType result;
}
