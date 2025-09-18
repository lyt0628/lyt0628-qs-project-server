package icu.lyt0628.qs.api.stream;


public interface ISubscriptionBuilder<TReq, TResp> {
    ISubscriptionHolder<TReq, TResp> build();
}
