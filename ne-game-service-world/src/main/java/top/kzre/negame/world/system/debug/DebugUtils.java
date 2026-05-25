package top.kzre.negame.world.system.debug;


import top.kzre.negame.world.ecs.EcsComponentManager;

import static top.kzre.negame.world.constant.EcsComponentKeys.DEBUG_MESSAGE;
import static top.kzre.negame.world.constant.EcsComponentKeys.DEBUG_TAG;

public final class DebugUtils {
    private DebugUtils() {
    }

    /**
     * 为实体添加调试标记，系统将自动周期性打印其状态
     */
    public static void tagEntity(EcsComponentManager ecs, String entityId) {
        if (!ecs.hasEcsComponent(entityId, DEBUG_TAG)) {
            ecs.addEcsComponent(entityId, new DebugTagComponent());
        }
    }

    /**
     * 移除调试标记
     */
    public static void untagEntity(EcsComponentManager ecs, String entityId) {
        ecs.removeEcsComponent(entityId, DEBUG_TAG);
    }

    /**
     * 发送一条一次性调试消息，将在下一帧被打印并删除
     */
    public static void log(EcsComponentManager ecs, String entityId, String message) {
        ecs.addEcsComponent(entityId, new DebugMessageComponent(message));
    }

    /**
     * 快速打印不挂载到实体上的全局消息（挂载到任意一个已存在的实体上）
     */
    public static void log(EcsComponentManager ecs, String message) {
        // 挂载到特殊标识 "system_debug" 上，若不存在则创建该实体
        if (!ecs.hasEcsComponent("system_debug", DEBUG_MESSAGE)) {
            ecs.addEcsComponent("system_debug", new DebugMessageComponent(message));
        } else {
            // 若已有消息，替换内容（需要特殊处理，这里简化为仅保留最新）
            ecs.removeEcsComponent("system_debug", DEBUG_MESSAGE);
            ecs.addEcsComponent("system_debug", new DebugMessageComponent(message));
        }
    }
}