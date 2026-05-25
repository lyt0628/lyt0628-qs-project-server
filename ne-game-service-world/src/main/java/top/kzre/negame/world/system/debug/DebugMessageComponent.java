package top.kzre.negame.world.system.debug;

import top.kzre.negame.world.ecs.EcsComponent;

public class DebugMessageComponent implements EcsComponent {
    private final String message;

    public DebugMessageComponent(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}