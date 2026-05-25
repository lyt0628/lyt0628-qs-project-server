package top.kzre.negame.world.util;

import top.kzre.negame.world.ecs.ComponentKey;
import top.kzre.negame.world.ecs.EcsComponent;
import top.kzre.negame.world.ecs.EcsComponentManager;
import top.kzre.negame.world.ecs.WorldSystemManager;

import java.util.Optional;
import java.util.function.Supplier;

public final class EcsUtils {
     public  static <T extends EcsComponent> T  getOrAddComponent(WorldSystemManager manager,
                                                                  String entityId,
                                                                  ComponentKey<T> key,
                                                                  Supplier<T> creator){
         Optional<T> ecsComponent = manager.getEcsComponent(entityId, key);
         if(ecsComponent.isEmpty()){
             T component = creator.get();
             manager.addEcsComponent(entityId, component);

             return component;
         }
         return ecsComponent.get();
     }
}
