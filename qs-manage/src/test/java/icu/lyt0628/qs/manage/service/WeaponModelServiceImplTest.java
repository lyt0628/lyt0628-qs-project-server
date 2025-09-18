package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.item.WeaponImplementType;
import icu.lyt0628.qs.model.item.WeaponModel;
import icu.lyt0628.qs.model.item.WeaponType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;

import java.util.Objects;

@SpringBootTest
class WeaponModelServiceImplTest {
    @Autowired
    private WeaponModelServiceImpl weaponModelService;

    @Test
    void saveWeaponModel() {
        WeaponModel model = new WeaponModel();
        model.setClassId("katana");

        model.setType(WeaponType.KATANA);
        model.setImagePath("katana.jpg");
        model.setPrefabPath("katana.asset");
        model.setImplementType(WeaponImplementType.SIMPLE_MODULE_WEAPON);

        StepVerifier.create(weaponModelService.saveWeaponModel(model))
                .expectNextMatches(m->
                        Objects.equals(m.getClassId(), model.getClassId()))
                .verifyComplete();
    }
}