package top.kzre.negame.world.config;

import icu.lyt0628.image.DefaultImageReaderFactory;
import icu.lyt0628.image.ImageReaderFactory;
import icu.lyt0628.physics.api.PhysicWorld;
import icu.lyt0628.physics.api.PhysicsDomainFactory;
import icu.lyt0628.physics.jbullet.JBulletDomainFactory;
import icu.lyt0628.physics.jbullet.JBulletPhysicWorld;
import org.luaj.vm2.Globals;
import org.luaj.vm2.lib.jse.JsePlatform;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

@Configuration
@EnableConfigurationProperties(WorldConfig.class) // 启用 WorldConfig
public class WorldServerConfig {

    @Bean
    @Scope("prototype")
    public PhysicWorld physicWorld() {
        return new JBulletPhysicWorld();
    }

    @Bean
    public PhysicsDomainFactory physicsDomainFactory() {
        return new JBulletDomainFactory();
    }

    @Bean
    public ImageReaderFactory imageReaderFactory() {
        return new DefaultImageReaderFactory();
    }


//     @Bean
//     @Scope("prototype")
//     public Globals luaGlobals() {
//         return JsePlatform.standardGlobals();
//     }
}