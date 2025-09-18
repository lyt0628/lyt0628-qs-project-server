package icu.lyt0628.qs.client.player;


import icu.lyt0628.qs.client.spawn.GameEntityManager;
import icu.lyt0628.qs.common.ecs.ComponentBase;
import icu.lyt0628.qs.core.world.components.GameObject;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * TODO 请求使用 ECS 替代，同步使用实体级别的 同步器
 */
@Slf4j
@Component
public class PlayerCharacterHolderBehaviour  extends ComponentBase
        implements PlayerCharacterHolder {
    @Getter
    @Setter
    private String characterEntityId;


    @Override
    public GameObject getCharacter() {
        if(StringUtils.isBlank(characterEntityId)){
            return null;
        }
        GameEntityManager entityManager = getEntity().getComponent(GameEntityManager.class);
        if(entityManager.existsGameEntity(characterEntityId)){
            return entityManager.getGameEntity(characterEntityId).getGameObject();
        }
        return null;
    }
}
