package icu.lyt0628.qs.api.stream;

import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;


@Component
public class ContextSubscriptionManager implements SubscriptionManager {
    @Autowired
    ApplicationContext context;


    @Getter
    @Setter
    GenericSubscriptionManager registry;

    @Override
    public void register(StreamSubscription streamSubscription) {
        registry.register(streamSubscription);
    }

    @Override
    public void completeRequest(StreamSubscription streamSubscription) {
        registry.completeRequest(streamSubscription);
    }

    @Override
    public Mono<StreamSubscription> getSubscriptionReactively(String path) {
        return registry.getSubscriptionReactively(path)
                .cache()
                .hasElement()
                .doOnNext(has ->{
                    if(!has){
                        var subscription = context.getBean(path, StreamSubscription.class);
                        registry.register(subscription);
                    }})
                .flatMap(ignore->registry.getSubscriptionReactively(path));
    }

    @Override
    public List<StreamSubscription> getAll() {
        return registry.getAll();
    }

}
