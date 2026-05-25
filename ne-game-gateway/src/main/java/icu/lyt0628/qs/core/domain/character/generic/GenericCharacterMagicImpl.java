package icu.lyt0628.qs.core.domain.character.generic;

import icu.lyt0628.qs.core.domain.magic.Magic;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class GenericCharacterMagicImpl
        implements GenericCharacterMagic {
    private Magic magic1;

    @Override
    public Magic getMagic(String magicId) {
        return null;
    }
}
