package top.kzre.negame.world.model;

import icu.lyt0628.physics.api.math.Vector3;


public record LocationSnapshot(long timestamp,
                               Vector3 position) {
}
