package icu.lyt0628.qs.domain.entityfactory;

public interface EntityFactoryRegistry {
    void registerByTag(String tag, EntityFactory factory);
}
