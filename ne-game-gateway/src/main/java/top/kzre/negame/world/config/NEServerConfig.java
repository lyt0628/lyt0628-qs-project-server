package top.kzre.negame.world.config;

import icu.lyt0628.image.DefaultImageReaderFactory;
import icu.lyt0628.image.ImageReaderFactory;
import icu.lyt0628.physics.api.PhysicWorld;
import icu.lyt0628.physics.api.PhysicsDomainFactory;
import icu.lyt0628.physics.jbullet.JBulletDomainFactory;
import icu.lyt0628.physics.jbullet.JBulletPhysicWorld;
import lombok.Getter;
import lombok.Setter;
import org.luaj.vm2.Globals;
import org.luaj.vm2.lib.jse.JsePlatform;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

@Setter
@Getter
@Configuration
@ConfigurationProperties(prefix = "qs.server")
public class NEServerConfig {
    private int port;
    private String luaScriptPath;

    @Bean
    @Scope("prototype")
    PhysicWorld physicWorld()
    {
        return new JBulletPhysicWorld();
    }

    @Bean
    PhysicsDomainFactory physicsDomainFactory()
    {
        return new JBulletDomainFactory();
    }

    @Bean
    ImageReaderFactory imageReaderFactory(){
        return new DefaultImageReaderFactory();
    }

    /**
     * Lua 环境，并非线程安全，执行时候提交到 Netty 调度
     */
    @Bean
    @Scope("prototype")
    Globals luaGlobal()
    {
//        Globals globals = new Globals();
//        globals.load(new BaseLib());       // 基本库（必需）
//        globals.load(new PackageLib());    // 包管理库
//        globals.load(new StringLib());     // 字符串库
        return JsePlatform.standardGlobals();
    }
}
