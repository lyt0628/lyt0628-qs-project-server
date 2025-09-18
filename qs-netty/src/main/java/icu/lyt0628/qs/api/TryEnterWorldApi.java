package icu.lyt0628.qs.api;

import icu.lyt0628.qs.api.builder.TryEnterWorldSubscriptionBuilder;
import icu.lyt0628.qs.api.stream.StreamSubscription;
import icu.lyt0628.qs.constant.MessagePaths;
import icu.lyt0628.qs.global.ClientManager;
import icu.lyt0628.qs.stereotype.QSApi;
import icu.lyt0628.qs.system.ClientLifecycleSystem;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Scope;

@Slf4j
@QSApi
public class TryEnterWorldApi {
    @Bean(MessagePaths.TRY_ENTER_WORLD)
    @Scope("prototype")
    public StreamSubscription tryEnterWorldSubscription(TryEnterWorldSubscriptionBuilder tryEnterWorldBuilder,
                                                        ClientManager clientManager,
                                                        ClientLifecycleSystem clientLifecycleSystem)
    {
       var subscriptionHolder = tryEnterWorldBuilder.build();
       var subscription = subscriptionHolder.subscription();

       subscriptionHolder.reqFlux()
               .map(o->subscription.getConnectionID())
               .map(clientManager::get)
               .flatMap(clientLifecycleSystem::enterWorld)
               .subscribe();

       return subscription;
    }
}
