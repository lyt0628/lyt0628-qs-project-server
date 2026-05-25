package top.kzre.negame.world.spawn;

import java.util.List;

public interface SpawnResult {
    List<SpawnTask> spawns();

    List<String> despawns();
}
