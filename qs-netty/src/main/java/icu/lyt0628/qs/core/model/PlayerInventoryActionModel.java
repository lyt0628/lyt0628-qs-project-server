package icu.lyt0628.qs.core.model;



public record PlayerInventoryActionModel(
        PlayerInventoryAction action,
        String itemId,
        int amount
) {
}
