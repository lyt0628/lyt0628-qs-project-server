package icu.lyt0628.qs.core.domain.character.agent;

import icu.lyt0628.physics.api.math.Vector2Interface;
import icu.lyt0628.qs.core.domain.character.Character;
import icu.lyt0628.qs.core.domain.character.GameCharacter;
import icu.lyt0628.qs.core.domain.character.Leveling;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import top.kzre.neframework.engine.ObjectBehaviourBase;

@Component
@Scope("prototype")
public class AgentCharacter extends ObjectBehaviourBase implements Character, GameCharacter, Leveling {
    private AgentCharacterModel model;

    public void construct(AgentCharacterModel model) {
        this.model = model;
    }

    @Override
    public void hit(Vector2Interface direction, float speed, float impactTime, float stopTime) {

    }

    @Override
    public void setMoveDirection(Vector2Interface direction) {

    }

    @Override
    public void die() {

    }

    @Override
    public boolean isDead() {
        return false;
    }

    @Override
    public void beginExternalControl() {

    }

    @Override
    public void endExternalControl() {

    }

    @Override
    public String getCharacterId() {
        if (model == null) {
            throw new RuntimeException();
        }
        return model.getCharacterId();
    }

    @Override
    public int getLevel() {
        if (model == null) {
            throw new RuntimeException();
        }
        return model.getLevel();
    }
}
