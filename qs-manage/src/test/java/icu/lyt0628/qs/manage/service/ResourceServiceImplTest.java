package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.resourcemanager.ResourceLocation;
import icu.lyt0628.qs.model.resourcemanager.ResourceTypes;
import icu.lyt0628.qs.repo.ResourceLocationRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ResourceServiceImplTest {
    @Autowired
    private ResourceLocationRepo resourceLocationRepo;

    void createResourceLocation(){
        ResourceLocation location = new ResourceLocation();
        location.setResourceType(ResourceTypes.TERRAIN_HEIGHT_MAP_RAW16_PC_513x513);

    }
}