package icu.lyt0628.qs.core.domain.character.generic;

import lombok.Data;


/**
 * 构造完之后引用就不要再改变了
 */
@Data
public final class GenericCharacterModelImpl implements GenericCharacterModel {

    private final GenericCharacterEquipment equipment;
    private final GenericCharacterMagic magic;
    private final String characterId;
    private final CompositeGenericCharacterModelListener listener = new CompositeGenericCharacterModelListener();
    private boolean isDead;
    private int level;

    public GenericCharacterModelImpl(String characterId, int level) {
        this.characterId = characterId;
        this.equipment = new GenericCharacterEquipmentImpl();
        this.magic = new GenericCharacterMagicImpl();
        this.level = level;
    }


    @Override
    public boolean isDead() {
        return isDead;
    }

    @Override
    public void setDead(boolean isDead) {
        if (this.isDead == isDead) {
            return;
        }
        this.isDead = isDead;

        if (isDead) {
            listener.onEvent(GenericCharacterModelEvent.CHARACTER_DIE, this);
        }
    }

    @Override
    public void addListener(GenericCharacterModelListener listener) {
        this.listener.register(listener);
    }

    @Override
    public void removeListener(GenericCharacterModelListener listener) {
        this.listener.unregister(listener);
    }
}
