package icu.lyt0628.qs.api;

import icu.lyt0628.qs.service.PlayerInventoryService;
import org.springframework.stereotype.Controller;

/**
 * 仓库物品的CRUD
 */
@Controller
public class PlayerInventoryActionRequestHandler {
    private final PlayerInventoryService inventoryService;

    public PlayerInventoryActionRequestHandler(PlayerInventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }


}
