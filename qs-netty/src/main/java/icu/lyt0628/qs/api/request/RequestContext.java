package icu.lyt0628.qs.api.request;

import icu.lyt0628.qs.common.ecs.Entity;

/**
 * 请求上下文
 */
public interface RequestContext {
    Entity getClient();
}
