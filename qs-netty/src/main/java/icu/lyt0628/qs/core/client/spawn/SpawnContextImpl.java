package icu.lyt0628.qs.core.client.spawn;


import icu.lyt0628.physics.api.math.Vector3;
import top.kzre.neframework.core.Entity;


public record SpawnContextImpl(Vector3 concernPosition,
                               Entity client)
        implements SpawnContext {

}
