package icu.lyt0628.qs.domain.character.view.generic;

/**
 * 使用了基于模个行为视图的api，但是实体未持有该视图
 * 处理方法是打日志，然后直接忽视行为
 */
public class BehaviourViewNotFoundException extends RuntimeException {
    public BehaviourViewNotFoundException(String message) {
        super(message);
    }
}
