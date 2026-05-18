package icu.lyt0628.qs.core.domain.util;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public class CompositeCondition implements Condition{
    private final LogicOp op;
    private final List<Condition> conditions;

    public CompositeCondition(LogicOp op, List<Condition> conditions) {
        this.op = op;
        this.conditions = conditions;
    }

    @Override
    public Mono<Boolean> isSatisfied(ConditionContext context) {

        return Flux.fromIterable(conditions).flatMap(cond->cond.isSatisfied(context))
                .collectList()
                .map(bs->{
                     switch (op) {
                        case LogicOp.AND -> {
                             return bs.stream().allMatch(b->b);
                         }
                         case OR -> {
                             return bs.stream().anyMatch(b->b);
                         }
                         case NOT -> {
                             return bs.stream().noneMatch(b->b);
                         }
                         case null, default -> {
                             return false;
                         }
                    }
                });
    }

    @Override
    public ConditionType getType() {
        return ConditionType.COMPOSITE;
    }
}
