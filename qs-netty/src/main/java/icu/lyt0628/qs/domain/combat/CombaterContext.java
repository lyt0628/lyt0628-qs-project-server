package icu.lyt0628.qs.domain.combat;

public interface CombaterContext {
    /**
     * 张骞战斗者的战斗数据
     */
    Combater combater();

    /**
     * 如果是事件驱动的上下文，否则为null
     */
    CombaterEvent event();
}
