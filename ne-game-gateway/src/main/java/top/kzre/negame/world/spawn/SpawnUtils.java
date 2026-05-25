package top.kzre.negame.world.spawn;

import java.util.*;

public final class SpawnUtils {

    private SpawnUtils() {
    }

    /**
     * 将多个层级的 spawn / despawn 合并，按优先级从低到高应用。
     *
     * @param layers 每个元素代表一个层级，包含 spawn 实体 ID 列表和 despawn 实体 ID 集合
     * @return 包含最终 spawn 列表和全局 despawn 集合的结果
     */
    public static MergedLayer mergeLayers(List<Layer> layers) {
        Map<String, SpawnTask> spawnMap = new LinkedHashMap<>();
        Set<String> despawnSet = new HashSet<>();

        for (Layer layer : layers) {
            // 先处理 despawn：移除同 rid 的已生成实体
            if (layer.despawns != null) {
                for (String rid : layer.despawns) {
                    despawnSet.add(rid);
                    spawnMap.remove(rid);
                }
            }
            // 再处理 spawn：覆盖或新增
            if (layer.spawns != null) {
                for (SpawnTask task : layer.spawns) {
                    spawnMap.put(task.getEntityRid(), task);
                }
            }
        }
        // 最终确保全局 despawn 的实体被删掉
        despawnSet.forEach(spawnMap::remove);
        return new MergedLayer(new ArrayList<>(spawnMap.values()), new ArrayList<>(despawnSet));
    }

    /**
     * 合并多个 SpawnResult（通常用于多个故事/多个章节的聚合）
     */
    public static SpawnResult mergeResults(List<SpawnResult> results) {
        Map<String, SpawnTask> spawnMap = new LinkedHashMap<>();
        Set<String> despawnSet = new HashSet<>();
        for (SpawnResult r : results) {
            for (String rid : r.despawns()) {
                despawnSet.add(rid);
                spawnMap.remove(rid);
            }
            for (SpawnTask t : r.spawns()) {
                spawnMap.put(t.getEntityRid(), t);
            }
        }
        despawnSet.forEach(spawnMap::remove);
        return new SpawnResult(new ArrayList<>(spawnMap.values()), new ArrayList<>(despawnSet));
    }

    // 工具类，承载一个层级的生成数据
    public static class Layer {
        final List<SpawnTask> spawns;   // 可为 null
        final Set<String> despawns;     // 可为 null

        public Layer(List<SpawnTask> spawns, Set<String> despawns) {
            this.spawns = spawns;
            this.despawns = despawns;
        }
    }

    // 合并后的结果
    public static class MergedLayer {
        public final List<SpawnTask> spawns;
        public final List<String> despawns;

        public MergedLayer(List<SpawnTask> spawns, List<String> despawns) {
            this.spawns = spawns;
            this.despawns = despawns;
        }

        public SpawnResult toSpawnResult() {
            return new SpawnResult(spawns, despawns);
        }
    }
}