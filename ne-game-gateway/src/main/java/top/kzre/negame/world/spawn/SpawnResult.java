package top.kzre.negame.world.spawn;

import java.util.List;


public record SpawnResult(List<SpawnTask> spawns,
                          List<String> despawns) {
    public static SpawnResult empty() {
        return new SpawnResult(List.of(), List.of());
    }
}
