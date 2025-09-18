package icu.lyt0628.qs.util.idgenerator;

public interface QSIdSpec {
    /**
     * 我们当前最高级别资源聚合根就是 player
     * 暂且
     */
    IdGenerator playerId();

    /**
     * 物品id生成器
     * 采用递增的规则
     */
    IdGenerator itemId();
}
