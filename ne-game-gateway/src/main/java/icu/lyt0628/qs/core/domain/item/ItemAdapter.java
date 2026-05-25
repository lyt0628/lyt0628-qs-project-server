package icu.lyt0628.qs.core.domain.item;

import lombok.Data;

/**
 * Model 和Domain 最大区别是 Domain 没有
 * 客户端专属的数据，像是 图片路径之类的
 * 服务器更要缓存享元了，
 */
@Data
public abstract class ItemAdapter implements Item {
    private final String id;
    private final String classId;
    private final String description;
    public ItemAdapter(String id, String classId, String description) {
        this.id = id;
        this.classId = classId;
        this.description = description;
    }
}
