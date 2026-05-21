package icu.lyt0628.qs.core.domain.combat;

public enum StackBehavior {
    NONE,      // 不可堆叠，重复添加时刷新持续时间
    REPLACE,   // 新效果替换旧效果
    ACCUMULATE // 堆叠层数增加，效果强度叠加
}