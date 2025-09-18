package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.entity.GenericCharacter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;

import java.util.Objects;

@SpringBootTest
class GenericCharacterServiceImplTest {
    @Autowired
    GenericCharacterServiceImpl genericCharacterService;

    @Test
    void saveGenericCharacter() {
        GenericCharacter character = new GenericCharacter();
        character.setEntityId("agent");
        character.setCombater(true);
        character.setAgent(true);
        character.setWeaponId("katana");

        StepVerifier.create(genericCharacterService.saveGenericCharacter(character))
                .expectNextMatches(c->
                        Objects.equals(c.getEntityId(), "agent")
                && !c.isCombater())
                .verifyComplete();
    }
}