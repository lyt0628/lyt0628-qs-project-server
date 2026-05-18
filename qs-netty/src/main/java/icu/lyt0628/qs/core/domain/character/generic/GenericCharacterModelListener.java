package icu.lyt0628.qs.core.domain.character.generic;

/**
 * 角色状态的运行时监听器。
 * 还是要有角色好，有角色能有更多的元素。
 */
public interface GenericCharacterModelListener {
    void onEvent(GenericCharacterModelEvent e, GenericCharacterModel model);
}