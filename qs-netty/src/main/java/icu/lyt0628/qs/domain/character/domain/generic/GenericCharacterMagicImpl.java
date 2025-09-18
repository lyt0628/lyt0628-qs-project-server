package icu.lyt0628.qs.domain.character.domain.generic;

import icu.lyt0628.qs.domain.magic.Magic;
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
