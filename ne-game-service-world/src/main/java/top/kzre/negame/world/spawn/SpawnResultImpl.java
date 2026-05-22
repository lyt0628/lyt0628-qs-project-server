package top.kzre.negame.world.spawn;


import java.util.List;


public record SpawnResultImpl(
        List<SpawnTask> spawns,
        List<String> despawns
) implements SpawnResult {
}
