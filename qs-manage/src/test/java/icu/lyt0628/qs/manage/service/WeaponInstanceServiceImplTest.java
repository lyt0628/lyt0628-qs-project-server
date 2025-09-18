package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.item.WeaponInstance;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;

import java.util.Objects;

@SpringBootTest
class WeaponInstanceServiceImplTest {
    @Autowired
    private WeaponInstanceServiceImpl weaponInstanceService;

    @Test
    void saveWeaponInstance() {
        WeaponInstance instance = new WeaponInstance();
        instance.setId("lyt0628-weapon-001");
        instance.setClassId("katana");
        instance.setLevel(0);
        StepVerifier.create(weaponInstanceService.saveWeaponInstance(instance))
                .expectNextMatches(i->
                        Objects.equals(i.getClassId(), instance.getClassId()))
                .verifyComplete();
    }

    @Test
    void getWeaponInstanceById() {
        StepVerifier.create(weaponInstanceService.getWeaponInstanceById("lyt0628-weapon-001"))
                .expectNextMatches(i->
                        Objects.equals(i.getClassId(), "katana"))
                .verifyComplete();
    }
}