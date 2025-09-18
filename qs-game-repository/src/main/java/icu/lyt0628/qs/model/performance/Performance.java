package icu.lyt0628.qs.model.performance;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.logging.log4j.util.Strings;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

/**
 * 表演，主要的数据是元素，树形结构.
 * 单个表演层级简单，使用 父引用 来储存
 *
 */
@Data
@AllArgsConstructor
@Document
public abstract class Performance {
    /**
     * 表演id， TODO 内部的id随便赋予一个uuid
     */
    @Id
    private String id;

    /**
     * 父表演的Id，如果没有父表演为null
     */
    private String parentId;
    /**
     * 相对于父表演的定位方式
     */
    private PerformancePosition position;
    /**
     * 相对于定位的偏移, 使用原始字段能确保不会有NULL异常
     */
    private float offset;
    private boolean fillParent;
    private boolean wrapContent;

    public Performance(){
        position = PerformancePosition.START;
    }


    /**
     * 不用嵌套表演，因为维护起来很麻烦
     */
    @Transient
    private transient List<Performance> children = new ArrayList<>();

    public List<Performance> getChildren(){
        // 自动地赋予子表演 parentId 的值
        children.forEach(c->c.parentId = this.id);

        return children;
    }

    /**
     * 表演的具体类型枚举值, 与具体表演类型一一对应
     */
    public abstract PerformanceType getType();

    public boolean isRoot(){
        return Strings.isBlank(parentId);
    }
}
