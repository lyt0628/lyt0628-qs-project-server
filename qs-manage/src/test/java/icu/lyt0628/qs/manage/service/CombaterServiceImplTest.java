package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.combat.Combater;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;

import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CombaterServiceImplTest {
    @Autowired
    CombaterServiceImpl combaterService;

    @Test
    void saveCombater() {
        Combater combater = new Combater();
        combater.setEntityId("agent");
        combater.setHealth(100f);
        combater.setMana(100f);
        combater.setAttackPower(1);
        combater.setDefence(1);
        combater.setMagicPower(1);
        combater.setMagicDefence(1);
        StepVerifier.create(combaterService.saveCombater(combater))
                .expectNextMatches(c->
                        Objects.equals(c.getEntityId(), "lyt0628"))
                .verifyComplete();
    }
}