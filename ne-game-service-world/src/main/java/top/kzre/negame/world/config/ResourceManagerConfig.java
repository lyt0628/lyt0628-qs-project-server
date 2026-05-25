package top.kzre.negame.world.config;

import icu.lyt0628.image.ImageReaderFactory;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import top.kzre.neframework.resource.ClassPathResourceLocator;
import top.kzre.neframework.resource.ClassPathResourceProvider;
import top.kzre.neframework.resource.ResourceImporter;
import top.kzre.neframework.resource.ResourceManager;
import top.kzre.negame.world.util.FBXFileResourceImporter;
import top.kzre.negame.world.util.HeightMapImporter;
import top.kzre.negame.world.util.HolesMapImporter;

@Configuration
public class ResourceManagerConfig {
    private final ImageReaderFactory factory;

    public ResourceManagerConfig(ImageReaderFactory factory) {
        this.factory = factory;
    }

    @PostConstruct
    public void registerImporters() {
        ResourceManager.addResourceProvider(new ClassPathResourceProvider());
        ResourceManager.addResourceLocator(new ClassPathResourceLocator());

        ResourceImporter.register(new HeightMapImporter(factory));
        ResourceImporter.register(new HolesMapImporter(factory));
        ResourceImporter.register(new FBXFileResourceImporter());
    }
}