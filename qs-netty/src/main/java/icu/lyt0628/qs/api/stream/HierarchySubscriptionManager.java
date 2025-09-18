package icu.lyt0628.qs.api.stream;

public interface HierarchySubscriptionManager extends SubscriptionManager {
    void setParent(SubscriptionManager registry);
    SubscriptionManager getParent();
}
