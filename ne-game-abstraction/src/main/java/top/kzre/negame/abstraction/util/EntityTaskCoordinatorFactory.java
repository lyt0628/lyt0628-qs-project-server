package top.kzre.negame.abstraction.util;

import top.kzre.neframework.core.Entity;
import top.kzre.negame.abstraction.util.progress.TaskCoordinator;

@FunctionalInterface
public interface EntityTaskCoordinatorFactory {
    TaskCoordinator create(Entity entity);
}
