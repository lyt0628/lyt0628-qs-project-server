package top.kzre.negame.game.entity.config;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.stereotype.Component;

import top.kzre.negame.game.character.entitybuilder.EntityBuilder;
import top.kzre.negame.game.character.entitybuilder.EntityBuilderDispatcher;
import top.kzre.negame.game.character.entitybuilder.EntityFactoryRegistry;


@Slf4j
@Component
public class EntityBuilderPostProcessor implements BeanPostProcessor {

    private final EntityFactoryRegistry registry;

    public EntityBuilderPostProcessor(EntityFactoryRegistry registry) {
        this.registry = registry;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (!(bean instanceof EntityBuilder)) {
            return bean;
        }

        Class<?> beanClass = bean.getClass();
        EntityMapping annotation = beanClass.getAnnotation(EntityMapping.class);
        if (annotation == null) {
            return bean;
        }

        String[] entityTypes = annotation.value();

        for (String type : entityTypes) {
            registry.registerByEntityType(type, (top.kzre.negame.game.character.entitybuilder.EntityBuilder) bean);
            log.info("Auto-registered EntityBuilder: type='{}', builder={}", type, beanClass.getSimpleName());
        }

        return bean;
    }
}
