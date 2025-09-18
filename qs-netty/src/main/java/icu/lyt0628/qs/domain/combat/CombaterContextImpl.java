package icu.lyt0628.qs.domain.combat;

public record CombaterContextImpl(Combater combater,
                                  CombaterEvent event)
        implements CombaterContext {
}
