package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.constant.Constants;
import icu.lyt0628.qs.model.entity.Entity;
import icu.lyt0628.qs.model.entity.EntityTypes;
import icu.lyt0628.qs.model.math.Quaternion;
import icu.lyt0628.qs.model.math.Vector3;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;

import java.util.Objects;
import java.util.UUID;

@SpringBootTest
class EntityServiceImplTest {

    @Autowired
    private EntityServiceImpl entityService;

    @Test
    void createEntity() {
        Entity entity = new Entity();
        entity.setEntityId(UUID.randomUUID().toString());
        entity.setType(EntityTypes.INTERACTABLE_NPC);
        entity.setPrefab("NPC001");
        entity.setPosition(new Vector3(50, 0, 50));
        entity.setRotation(new Quaternion(0, 0, 0, 1));
        // 服务器也必须配置预制体，因为至少服务器也需要碰撞体

        StepVerifier.create(entityService.createEntity(entity))
                .expectNextMatches(e-> e.getEntityId() != null
                && Objects.equals(e.getType(), EntityTypes.INTERACTABLE_NPC))
                .verifyComplete();
    }

    @Test
    void setPosition() {
        StepVerifier.create(entityService.setPosition("d21f9796-6e97-4588-a6a0-1af6a8bec123",
                        new Vector3(1, 2, 3)))
                .expectNextMatches(e-> e.getEntityId() != null
                        && e.getPosition().getX() == 1
                        && e.getPosition().getY() == 2
                        && e.getPosition().getZ() == 3)
                .verifyComplete();
    }

    @Test
    void getEntitiesByType() {
        Entity entity = new Entity();
        entity.setEntityId("");
        entity.setType(EntityTypes.INTERACTABLE_NPC);
        entity.setPrefab("");
        entity.setPosition(new Vector3(0, 0, 0));
        entity.setRotation(new Quaternion(0, 0, 0, 1));
        StepVerifier.create(entityService.createEntity(entity))
                .expectNext()
                .verifyComplete();
    }

    @Test
    void getEntitiesByPrefab() {
        Entity entity = new Entity();
        entity.setEntityId(Constants.ENTITY_SHAISTA_ID);
        entity.setPrefab("shaista_a1c1e1_001"); // 角色谢斯塔，在 主线 a1c1e1 事件中出现，事件中的谢斯塔编号是 001
        entity.setType(EntityTypes.INTERACTABLE_NPC); // 作用是可交互npc，提供 菲利斯进入明石魔学的导览功能, 菲利斯到达召唤魔法教室后despawn
        entity.setPosition(Vector3.zero);
        entity.setRotation(Quaternion.identity);

        StepVerifier.create(entityService.createEntity(entity))
                .expectNext(entity)
                .verifyComplete();
    }
}