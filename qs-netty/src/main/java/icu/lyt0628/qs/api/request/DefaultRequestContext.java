package icu.lyt0628.qs.api.request;


import lombok.AllArgsConstructor;
import lombok.Getter;
import top.kzre.neframework.core.Entity;

@Getter
@AllArgsConstructor
public class DefaultRequestContext implements RequestContext{
    private Entity client;
}
