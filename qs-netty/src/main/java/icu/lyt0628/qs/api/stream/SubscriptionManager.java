package icu.lyt0628.qs.api.stream;

import reactor.core.publisher.Mono;

import java.util.List;

public interface SubscriptionManager  {
    void register(StreamSubscription streamSubscription);
    void completeRequest(StreamSubscription streamSubscription);
//    void completeResponse(StreamSubscription streamSubscription);
    Mono<StreamSubscription> getSubscriptionReactively(String path);
    List<StreamSubscription> getAll();

}
