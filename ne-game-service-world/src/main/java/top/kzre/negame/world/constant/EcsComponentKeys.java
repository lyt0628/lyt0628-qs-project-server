package top.kzre.negame.world.constant;


import top.kzre.negame.world.ecs.ComponentKey;
import top.kzre.negame.world.system.debug.DebugMessageComponent;
import top.kzre.negame.world.system.debug.DebugTagComponent;
import top.kzre.negame.world.system.move.MoveIntentComponent;

public final class EcsComponentKeys {
    public static final ComponentKey<DebugTagComponent> DEBUG_TAG =
            ComponentKey.valueOf("debug_tag", DebugTagComponent.class);
    public static final ComponentKey<DebugMessageComponent> DEBUG_MESSAGE =
            ComponentKey.valueOf("debug_message", DebugMessageComponent.class);
    public static final ComponentKey<MoveIntentComponent> PLAYER_MOVE_INTENT =
            ComponentKey.valueOf("player_input", MoveIntentComponent.class);

    private EcsComponentKeys() {
    }
}
