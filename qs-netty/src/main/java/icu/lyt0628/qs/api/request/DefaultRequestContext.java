package icu.lyt0628.qs.api.request;

import icu.lyt0628.qs.common.ecs.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class DefaultRequestContext implements RequestContext{
    private Entity client;
}
