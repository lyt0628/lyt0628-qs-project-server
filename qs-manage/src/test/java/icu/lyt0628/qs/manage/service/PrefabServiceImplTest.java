package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.constant.Constants;
import icu.lyt0628.qs.model.prefab.PrefabBehaviourType;
import icu.lyt0628.qs.model.math.Quaternion;
import icu.lyt0628.qs.model.math.Vector3;
import icu.lyt0628.qs.model.prefab.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;

import java.util.Objects;

@SpringBootTest
class PrefabServiceImplTest {

    @Autowired
    private PrefabServiceImpl prefabService;

    @Test
    void savePrefab() {
        Prefab prefab = new Prefab();
        prefab.setId("lyt0628");

        prefab.getComponents().add(new SimpleComponent(PrefabBehaviourType.KINEMATIC_CHARACTER_CONTROLLER));
        prefab.getComponents().add(new SimpleComponent(PrefabBehaviourType.MOVE_SYNCHRONIZER));
//        prefab.getComponents().add(new GenericAgent());
//        prefab.getComponents().add(new SimpleComponent(PrefabBehaviourType.SAMURAI_AGENT_CONTROLLER));
        StepVerifier.create(prefabService.createPrefab(prefab))
                .expectNextMatches(p-> Objects.equals(p.getId(), "lyt0628"))
                .verifyComplete();
    }

    @Test
    void createPrefab() {
        // 现在是要创建 谢斯塔的实体
        Prefab prefab = new Prefab();
        prefab.setId("p_shaista"); // 服务器和客户端的预制体名称要保持一致,如果实体仅仅在客户端存在，就无需设置服务器预制体
        StepVerifier.create(prefabService.createPrefab(prefab))
                .expectNext(prefab)
                .verifyComplete();
    }

    @Test
    void addComponent() {
        Prefab prefab = new Prefab();
        prefab.setId("NPC001");

        StepVerifier.create(prefabService.createPrefab(prefab))
                .expectNextMatches(p-> Objects.equals(p.getId(), "NPC001"))
                .verifyComplete();
    }

    @Test
    void setPrefabTransform() {

    }

    @Test
    void getAllPrefab() {
        StepVerifier.create(prefabService.getAllPrefab()).verifyComplete();
    }

    @Test
    void getPrefabById() {
        StepVerifier.create(prefabService.getPrefabById("agent"))
                .expectNextMatches(p-> Objects.equals(p.getId(), "agent"))
                .verifyComplete();
    }
}