package top.kzre.negame.game.character.entitybuilder;

public interface EntityFactoryRegistry {
    void registerByEntityType(String type, EntityBuilder factory);
}
