package icu.lyt0628.qs.model.interact;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class EventInteraction extends Interaction {
    private String eventId;

    @Override
    public InteractionType getType() {
        return InteractionType.EVENT;
    }
}
