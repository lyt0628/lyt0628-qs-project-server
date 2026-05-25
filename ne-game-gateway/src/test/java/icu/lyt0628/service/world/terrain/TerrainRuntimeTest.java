package icu.lyt0628.service.world.terrain;

import icu.lyt0628.physics.api.PhysicWorld;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import top.kzre.neframework.engine.GameWorld;

@SpringBootTest
public class TerrainRuntimeTest {
    @Autowired
    GameWorld worldService;

    @Test
    void getHeight() {
        PhysicWorld world = worldService.getWorld();


    }
}
