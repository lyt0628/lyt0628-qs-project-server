package icu.lyt0628.qs.model.interact;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class DialogInteraction extends Interaction {
    private String dialogId;

    @Override
    public InteractionType getType() {
        return InteractionType.DIALOG;
    }
}
