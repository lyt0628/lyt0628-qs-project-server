package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.player.PlayerInventory;
import icu.lyt0628.qs.repo.PlayerInventoryRepo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;

import java.util.Objects;

@SpringBootTest
class PlayerInventoryServiceImplTest {
    @Autowired
    private PlayerInventoryRepo playerInventoryRepo;
    @Autowired
    private PlayerInventoryServiceImpl playerInventoryService;
    @Test
    void getPlayerInventory() {
        PlayerInventory playerInventory = new PlayerInventory();
        playerInventory.setPlayerId("lyt0628");
        StepVerifier.create(playerInventoryRepo.save(playerInventory))
                .expectNextMatches(p->
                        Objects.equals(p.getPlayerId(), playerInventory.getPlayerId()))
                .verifyComplete();
    }

    @Test
    void addWeapon() {
        StepVerifier.create(playerInventoryService.addWeapon(
                "lyt0628", "lyt0628-weapon-001"
        )).expectNextMatches(playerInventory ->
                Objects.equals(playerInventory.getPlayerId(), "lyt0628")
        && playerInventory.getWeapons().size() == 1)
                .verifyComplete();
    }

    @Test
    void addProp() {
    }
}