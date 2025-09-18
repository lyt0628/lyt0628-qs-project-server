package icu.lyt0628.qs.domain.combat;

/**
 * 向外暴露战斗状态的组件
 * CombaterHolder 供状态维护对象使用，像是System
 * 这个接口用于暴露 领域逻辑，像是死亡之类的 二级状态
 * 与Combater 不同，二级状态需要多个组件的状态一起协调才能完成
 * 像是复活之类的复杂行为， Combater 是影响二级状态的主要因素
 */
public interface CombaterFacade {
    /**
     * 战斗者是否处于死亡状态
     */
    boolean isDead();

    /**
     * 复活
     */
//    Mono<Void> relive();
}
