package top.kzre.negame.world.config;

import icu.lyt0628.image.DefaultImageReaderFactory;
import icu.lyt0628.image.ImageReaderFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ImageFactoryConfig {
    @Bean
    ImageReaderFactory imageReaderFactory() {
        return new DefaultImageReaderFactory();
    }
}
