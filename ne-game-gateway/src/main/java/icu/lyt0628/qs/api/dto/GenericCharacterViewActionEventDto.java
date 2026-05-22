package icu.lyt0628.qs.api.dto;


import icu.lyt0628.physics.api.math.Vector2Interface;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Objects;

@NoArgsConstructor
@AllArgsConstructor
@Data
public final class GenericCharacterViewActionEventDto {
    private String entityId;
    private GenericCharacterViewAction action;
    private Vector2Interface moveDirection;
    private boolean isDead;
    private float locomotionSpeed;

    public String entityId() {
        return entityId;
    }

    public GenericCharacterViewAction action() {
        return action;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (GenericCharacterViewActionEventDto) obj;
        return Objects.equals(this.entityId, that.entityId) &&
                Objects.equals(this.action, that.action);
    }

    @Override
    public int hashCode() {
        return Objects.hash(entityId, action);
    }

    @Override
    public String toString() {
        return "GenericCharacterViewEventDto[" +
                "entityRid=" + entityId + ", " +
                "action=" + action + ']';
    }

}
